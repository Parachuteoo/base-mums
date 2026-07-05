package com.base.mums.guide.domain.guide;

import java.math.BigDecimal;
import java.util.List;

public interface GuideRepository {

    Guide save(Guide guide);

    Guide findById(Long id);

    List<Guide> findList(String keyword, Integer status, int pageNum, int pageSize);

    long count(String keyword, Integer status);

    int updateById(Guide guide);

    int deleteById(Long id);

    int updateRating(Long id, BigDecimal newRating, int newCount);
}
