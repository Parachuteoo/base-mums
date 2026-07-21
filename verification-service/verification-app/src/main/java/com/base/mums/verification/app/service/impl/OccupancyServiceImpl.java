package com.base.mums.verification.app.service.impl;

import com.base.mums.verification.app.dto.OccupancyDTO;
import com.base.mums.verification.app.service.OccupancyService;
import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.verification.domain.gateway.OccupancyGateway;
import com.base.mums.verification.domain.occupancy.MuseumOccupancy;
import com.base.mums.verification.domain.occupancy.MuseumOccupancyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OccupancyServiceImpl implements OccupancyService {

    private final OccupancyGateway occupancyGateway;
    private final MuseumOccupancyRepository occupancyRepository;

    @Value("${verification.default-capacity:1000}")
    private int defaultCapacity;

    @Override
    public int enter(Long exhibitionId, String venue) {
        MuseumOccupancy occupancy = ensureOccupancy(exhibitionId, venue);
        ensureRedisInitialized(occupancy);
        int count = occupancyGateway.increment(exhibitionId, venue, occupancy.getMaxCapacity());
        if (count < 0) throw new BusinessException(409, "当前展厅已达到最大承载人数");
        occupancyRepository.syncCount(exhibitionId, venue, count);
        return count;
    }

    @Override
    public int exit(Long exhibitionId, String venue) {
        MuseumOccupancy occupancy = ensureOccupancy(exhibitionId, venue);
        ensureRedisInitialized(occupancy);
        int count = occupancyGateway.decrement(exhibitionId, venue);
        occupancyRepository.syncCount(exhibitionId, venue, count);
        return count;
    }

    @Override
    public int getCurrentCount(Long exhibitionId, String venue) {
        // Try Redis first, fall back to MySQL
        int count = occupancyGateway.getCurrent(exhibitionId, venue);
        if (count < 0) {
            return occupancyRepository.findByExhibitionAndVenue(exhibitionId, venue)
                    .map(MuseumOccupancy::getCurrentCount).orElse(0);
        }
        return count;
    }

    @Override
    public List<OccupancyDTO> getOccupancyByExhibition(Long exhibitionId) {
        List<MuseumOccupancy> list = occupancyRepository.findByExhibitionId(exhibitionId);
        return list.stream().map(o -> OccupancyDTO.builder()
                .exhibitionId(o.getExhibitionId()).venue(o.getVenue())
                .currentCount(realtimeCount(o)).maxCapacity(o.getMaxCapacity())
                .percentFull(percentFull(realtimeCount(o), o.getMaxCapacity())).build()).collect(Collectors.toList());
    }

    private MuseumOccupancy ensureOccupancy(Long exhibitionId, String venue) {
        return occupancyRepository.findByExhibitionAndVenue(exhibitionId, venue).orElseGet(() ->
                occupancyRepository.save(MuseumOccupancy.builder()
                        .exhibitionId(exhibitionId).venue(venue)
                        .currentCount(0).maxCapacity(defaultCapacity).build()));
    }

    private void ensureRedisInitialized(MuseumOccupancy occupancy) {
        if (occupancyGateway.getCurrent(occupancy.getExhibitionId(), occupancy.getVenue()) < 0) {
            occupancyGateway.init(occupancy.getExhibitionId(), occupancy.getVenue(), occupancy.getCurrentCount());
        }
    }

    private int realtimeCount(MuseumOccupancy occupancy) {
        int current = occupancyGateway.getCurrent(occupancy.getExhibitionId(), occupancy.getVenue());
        return current >= 0 ? current : occupancy.getCurrentCount();
    }

    private double percentFull(int current, Integer capacity) {
        return capacity == null || capacity <= 0 ? 0 : (double) current / capacity * 100;
    }
}
