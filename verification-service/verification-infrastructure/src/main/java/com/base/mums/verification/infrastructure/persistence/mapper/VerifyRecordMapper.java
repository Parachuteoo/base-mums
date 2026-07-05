package com.base.mums.verification.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.mums.verification.infrastructure.persistence.po.VerifyRecordPO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface VerifyRecordMapper extends BaseMapper<VerifyRecordPO> {
}
