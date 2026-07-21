package com.base.mums.commonsvc.infrastructure.persistence.converter;

import com.base.mums.commonsvc.domain.file.UploadedFile;
import com.base.mums.commonsvc.infrastructure.persistence.po.UploadedFilePO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UploadedFileConverter {

    UploadedFileConverter INSTANCE = Mappers.getMapper(UploadedFileConverter.class);

    @Mapping(target = "url", ignore = true)
    UploadedFile toDomain(UploadedFilePO po);

    UploadedFilePO toPO(UploadedFile domain);

    List<UploadedFile> toDomainList(List<UploadedFilePO> poList);
}
