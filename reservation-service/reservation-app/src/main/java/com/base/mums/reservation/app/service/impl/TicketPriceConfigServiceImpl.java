package com.base.mums.reservation.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.reservation.app.assembler.TicketPriceConfigAssembler;
import com.base.mums.reservation.app.dto.TicketPriceConfigCreateCommand;
import com.base.mums.reservation.app.dto.TicketPriceConfigDTO;
import com.base.mums.reservation.app.service.TicketPriceConfigService;
import com.base.mums.reservation.domain.ticket.TicketPriceConfig;
import com.base.mums.reservation.domain.ticket.TicketPriceConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class TicketPriceConfigServiceImpl implements TicketPriceConfigService {

    private final TicketPriceConfigRepository configRepository;
    private final TicketPriceConfigAssembler configAssembler;

    @Override
    public TicketPriceConfigDTO create(TicketPriceConfigCreateCommand cmd) {
        TicketPriceConfig config = configAssembler.toDomain(cmd);
        config.setStatus(1);
        config = configRepository.save(config);
        log.info("票价配置创建成功: exhibitionId={}, type={}, price={}",
                cmd.getExhibitionId(), cmd.getTicketType(), cmd.getPrice());
        return configAssembler.toDTO(config);
    }

    @Override
    public TicketPriceConfigDTO update(Long id, TicketPriceConfigCreateCommand cmd) {
        TicketPriceConfig existing = configRepository.findById(id)
                .orElseThrow(() -> new BusinessException(400, "票价配置不存在"));

        existing.setTicketType(cmd.getTicketType());
        existing.setPrice(cmd.getPrice());
        existing.setDescription(cmd.getDescription());

        configRepository.updateById(existing);
        return configAssembler.toDTO(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketPriceConfigDTO> findByExhibition(Long exhibitionId) {
        List<TicketPriceConfig> configs = configRepository.findByExhibitionId(exhibitionId);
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
    public void delete(Long id) {
        configRepository.findById(id)
                .orElseThrow(() -> new BusinessException(400, "票价配置不存在"));
        configRepository.deleteById(id);
    }
}
