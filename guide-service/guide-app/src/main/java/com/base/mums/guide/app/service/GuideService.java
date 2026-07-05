package com.base.mums.guide.app.service;

import com.base.mums.guide.app.dto.GuideCreateCommand;
import com.base.mums.guide.app.dto.GuideDTO;
import com.base.mums.guide.app.dto.GuidePageQuery;
import com.base.mums.guide.app.dto.GuideUpdateCommand;
import com.base.mums.guide.app.dto.PageResult;

public interface GuideService {

    PageResult<GuideDTO> findPage(GuidePageQuery q);

    GuideDTO findById(Long id);

    GuideDTO create(GuideCreateCommand cmd);

    GuideDTO update(GuideUpdateCommand cmd);

    void delete(Long id);

    /** Update guide status (0=inactive, 1=active) */
    GuideDTO updateStatus(Long id, Integer status);
}
