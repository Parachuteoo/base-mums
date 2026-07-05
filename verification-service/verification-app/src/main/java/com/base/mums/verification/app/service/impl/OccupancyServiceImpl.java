package com.base.mums.verification.app.service.impl;

import com.base.mums.verification.app.dto.OccupancyDTO;
import com.base.mums.verification.app.service.OccupancyService;
import com.base.mums.verification.domain.gateway.OccupancyGateway;
import com.base.mums.verification.domain.occupancy.MuseumOccupancy;
import com.base.mums.verification.domain.occupancy.MuseumOccupancyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OccupancyServiceImpl implements OccupancyService {

    private final OccupancyGateway occupancyGateway;
    private final MuseumOccupancyRepository occupancyRepository;

    @Override
    public int enter(Long exhibitionId, String venue) {
        return occupancyGateway.increment(exhibitionId, venue);
    }

    @Override
    public int exit(Long exhibitionId, String venue) {
        return occupancyGateway.decrement(exhibitionId, venue);
    }

    @Override
    public int getCurrentCount(Long exhibitionId, String venue) {
        // Try Redis first, fall back to MySQL
        int count = occupancyGateway.getCurrent(exhibitionId, venue);
        if (count == 0) {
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
                .currentCount(o.getCurrentCount()).maxCapacity(o.getMaxCapacity())
                .percentFull(o.percentFull()).build()).collect(Collectors.toList());
    }
}
