package com.base.mums.exhibition.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.mums.exhibition.infrastructure.persistence.po.ExhibitionPO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ExhibitionMapper extends BaseMapper<ExhibitionPO> {
}
