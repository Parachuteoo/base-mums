package com.base.mums.verification.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.verification.domain.occupancy.MuseumOccupancy;
import com.base.mums.verification.domain.occupancy.MuseumOccupancyRepository;
import com.base.mums.verification.infrastructure.persistence.converter.MuseumOccupancyConverter;
import com.base.mums.verification.infrastructure.persistence.mapper.MuseumOccupancyMapper;
import com.base.mums.verification.infrastructure.persistence.po.MuseumOccupancyPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MuseumOccupancyRepositoryImpl implements MuseumOccupancyRepository {

    private final MuseumOccupancyMapper mapper;
    private final MuseumOccupancyConverter converter;

    @Override
    public MuseumOccupancy save(MuseumOccupancy occupancy) {
        MuseumOccupancyPO po = converter.toPO(occupancy);
        if (po.getId() == null) { mapper.insert(po); } else { mapper.updateById(po); }
        return converter.toDomain(po);
    }

    @Override public Optional<MuseumOccupancy> findByExhibitionAndVenue(Long exhibitionId, String venue) {
        LambdaQueryWrapper<MuseumOccupancyPO> w = new LambdaQueryWrapper<>();
        w.eq(MuseumOccupancyPO::getExhibitionId, exhibitionId).eq(MuseumOccupancyPO::getVenue, venue);
        return Optional.ofNullable(converter.toDomain(mapper.selectOne(w)));
    }

    @Override public List<MuseumOccupancy> findByExhibitionId(Long exhibitionId) {
        LambdaQueryWrapper<MuseumOccupancyPO> w = new LambdaQueryWrapper<>();
        w.eq(MuseumOccupancyPO::getExhibitionId, exhibitionId);
        return converter.toDomainList(mapper.selectList(w));
    }

    @Override public int incrementCount(Long exhibitionId, String venue) {
        return mapper.adjustCount(exhibitionId, venue, 1);
    }

    @Override public int decrementCount(Long exhibitionId, String venue) {
        return mapper.adjustCount(exhibitionId, venue, -1);
    }

    @Override public int syncCount(Long exhibitionId, String venue, int currentCount) {
        return mapper.syncCount(exhibitionId, venue, currentCount);
    }
}
