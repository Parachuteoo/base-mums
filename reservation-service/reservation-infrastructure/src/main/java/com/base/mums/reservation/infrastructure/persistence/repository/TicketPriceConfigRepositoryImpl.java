package com.base.mums.reservation.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.reservation.domain.ticket.TicketPriceConfig;
import com.base.mums.reservation.domain.ticket.TicketPriceConfigRepository;
import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.reservation.infrastructure.persistence.converter.TicketPriceConfigConverter;
import com.base.mums.reservation.infrastructure.persistence.mapper.TicketPriceConfigMapper;
import com.base.mums.reservation.infrastructure.persistence.po.TicketPriceConfigPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.dao.DuplicateKeyException;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TicketPriceConfigRepositoryImpl implements TicketPriceConfigRepository {

    private final TicketPriceConfigMapper mapper;
    private final TicketPriceConfigConverter converter;

    @Override
    public TicketPriceConfig save(TicketPriceConfig config) {
        TicketPriceConfigPO po = converter.toPO(config);
        if (po.getId() == null) {
            try {
                mapper.insert(po);
            } catch (DuplicateKeyException exception) {
                throw new BusinessException(400, "该展览已配置此票种");
            }
            po = mapper.selectById(po.getId());
        } else {
            mapper.updateById(po);
        }
        TicketPriceConfig result = converter.toDomain(po);
        if (result.getId() == null) result.setId(po.getId());
        return result;
    }

    @Override
    public Optional<TicketPriceConfig> findById(Long id) {
        TicketPriceConfigPO po = mapper.selectById(id);
        return Optional.ofNullable(converter.toDomain(po));
    }

    @Override
    public List<TicketPriceConfig> findByExhibitionId(Long exhibitionId) {
        LambdaQueryWrapper<TicketPriceConfigPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TicketPriceConfigPO::getExhibitionId, exhibitionId);
        wrapper.orderByAsc(TicketPriceConfigPO::getTicketType);
        List<TicketPriceConfigPO> poList = mapper.selectList(wrapper);
        return converter.toDomainList(poList);
    }

    @Override
    public int updateById(TicketPriceConfig config) {
        TicketPriceConfigPO po = converter.toPO(config);
        return mapper.updateById(po);
    }

    @Override
    public int deleteById(Long id) {
        return mapper.deleteById(id);
    }
}
