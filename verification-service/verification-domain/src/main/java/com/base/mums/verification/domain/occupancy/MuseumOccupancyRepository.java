package com.base.mums.verification.domain.occupancy;

import java.util.List;
import java.util.Optional;

public interface MuseumOccupancyRepository {

    MuseumOccupancy save(MuseumOccupancy occupancy);

    Optional<MuseumOccupancy> findByExhibitionAndVenue(Long exhibitionId, String venue);

    List<MuseumOccupancy> findByExhibitionId(Long exhibitionId);

    int incrementCount(Long exhibitionId, String venue);

    int decrementCount(Long exhibitionId, String venue);

    int syncCount(Long exhibitionId, String venue, int currentCount);
}
