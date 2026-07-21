package com.base.mums.reservation.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.reservation.app.assembler.TicketPriceConfigAssembler;
import com.base.mums.reservation.app.dto.TicketPriceConfigCreateCommand;
import com.base.mums.reservation.app.dto.TicketPriceConfigDTO;
import com.base.mums.reservation.app.dto.TicketPriceConfigUpdateCommand;
import com.base.mums.reservation.app.service.TicketPriceConfigService;
import com.base.mums.reservation.domain.ticket.TicketPriceConfig;
import com.base.mums.reservation.domain.ticket.TicketPriceConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.math.BigDecimal;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class TicketPriceConfigServiceImpl implements TicketPriceConfigService {

    private final TicketPriceConfigRepository configRepository;
    private final TicketPriceConfigAssembler configAssembler;

    @Override
    public TicketPriceConfigDTO create(TicketPriceConfigCreateCommand cmd) {
        String ticketType = normalizeTicketType(cmd.getTicketType());
        validatePrice(ticketType, cmd.getPrice());
        boolean duplicate = configRepository.findByExhibitionId(cmd.getExhibitionId()).stream()
                .anyMatch(existing -> ticketType.equalsIgnoreCase(existing.getTicketType()));
        if (duplicate) {
            throw new BusinessException(400, "该展览已配置此票种");
        }
        cmd.setTicketType(ticketType);
        cmd.setDescription(trimToNull(cmd.getDescription()));
        TicketPriceConfig config = configAssembler.toDomain(cmd);
        config.setStatus(1);
        config = configRepository.save(config);
        log.info("票价配置创建成功: exhibitionId={}, type={}, price={}",
                cmd.getExhibitionId(), cmd.getTicketType(), cmd.getPrice());
        return configAssembler.toDTO(config);
    }

    @Override
    public TicketPriceConfigDTO update(Long id, TicketPriceConfigUpdateCommand cmd) {
        TicketPriceConfig existing = configRepository.findById(id)
                .orElseThrow(() -> new BusinessException(400, "票价配置不存在"));

        validatePrice(existing.getTicketType(), cmd.getPrice());
        existing.setPrice(cmd.getPrice());
        existing.setDescription(trimToNull(cmd.getDescription()));

        configRepository.updateById(existing);
        return configAssembler.toDTO(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketPriceConfigDTO> findByExhibition(Long exhibitionId, boolean includeDisabled) {
        List<TicketPriceConfig> configs = configRepository.findByExhibitionId(exhibitionId);
        if (!includeDisabled) {
            configs = configs.stream().filter(TicketPriceConfig::isEnabled).toList();
        }
        return configAssembler.toDTOList(configs);
    }

    @Override
    @Transactional(readOnly = true)
    public TicketPriceConfigDTO findById(Long id) {
        TicketPriceConfig config = configRepository.findById(id)
                .orElseThrow(() -> new BusinessException(400, "票价配置不存在"));
        return configAssembler.toDTO(config);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(400, "票价状态只支持0或1");
        }
        TicketPriceConfig existing = configRepository.findById(id)
                .orElseThrow(() -> new BusinessException(400, "票价配置不存在"));
        existing.setStatus(status);
        configRepository.updateById(existing);
    }

    @Override
    public void delete(Long id) {
        configRepository.findById(id)
                .orElseThrow(() -> new BusinessException(400, "票价配置不存在"));
        configRepository.deleteById(id);
    }

    private String normalizeTicketType(String ticketType) {
        return ticketType == null ? null : ticketType.trim().toUpperCase(Locale.ROOT);
    }

    private void validatePrice(String ticketType, BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(400, "票价不能小于0");
        }
        if ("FREE".equalsIgnoreCase(ticketType) && price.compareTo(BigDecimal.ZERO) != 0) {
            throw new BusinessException(400, "免费票价格必须为0");
        }
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
