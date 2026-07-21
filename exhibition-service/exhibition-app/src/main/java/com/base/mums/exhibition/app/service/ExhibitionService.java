package com.base.mums.exhibition.app.service;

import com.base.mums.exhibition.app.dto.*;

import java.util.List;

public interface ExhibitionService {

    PageResult<ExhibitionDTO> findPage(ExhibitionPageQuery q);

    List<ExhibitionDTO> findPublished();

    ExhibitionDTO findById(Long id);

    ExhibitionDTO create(ExhibitionCreateCommand cmd);

    ExhibitionDTO update(ExhibitionUpdateCommand cmd);

    void delete(Long id);

    /** 发布展览（草稿→已发布） */
    ExhibitionDTO publish(Long id);

    /** 关闭展览 */
    ExhibitionDTO close(Long id);

    /** 重新开放已闭展展览 */
    ExhibitionDTO reopen(Long id);
}
