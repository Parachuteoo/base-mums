package com.base.mums.verification.app.service;

import com.base.mums.verification.app.dto.OccupancyDTO;

import java.util.List;

public interface OccupancyService {
    int enter(Long exhibitionId, String venue);
    int exit(Long exhibitionId, String venue);
    int getCurrentCount(Long exhibitionId, String venue);
    List<OccupancyDTO> getOccupancyByExhibition(Long exhibitionId);
}
