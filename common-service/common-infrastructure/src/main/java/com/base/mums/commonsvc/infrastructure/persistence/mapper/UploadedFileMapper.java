package com.base.mums.commonsvc.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.mums.commonsvc.infrastructure.persistence.po.UploadedFilePO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UploadedFileMapper extends BaseMapper<UploadedFilePO> {
}
