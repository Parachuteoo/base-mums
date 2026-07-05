package com.base.mums.exhibition.domain.exhibition;

import java.util.List;
import java.util.Optional;

public interface ExhibitionRepository {

    Exhibition save(Exhibition exhibition);

    Optional<Exhibition> findById(Long id);

    Optional<Exhibition> findByCode(String exhibitionCode);

    List<Exhibition> findList(String keyword, Integer status, Long pageNum, Long pageSize);

    long count(String keyword, Integer status);

    int updateById(Exhibition exhibition);

    int deleteById(Long id);

    boolean existsByCode(String exhibitionCode);

    /** 查询有效期内已发布的展览 */
    List<Exhibition> findPublished();
}
