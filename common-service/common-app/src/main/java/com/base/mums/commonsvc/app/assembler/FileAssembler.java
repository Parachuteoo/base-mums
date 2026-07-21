package com.base.mums.commonsvc.app.assembler;

import com.base.mums.commonsvc.app.dto.FileUploadResultDTO;
import com.base.mums.commonsvc.domain.file.UploadedFile;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FileAssembler {

    FileUploadResultDTO toDTO(UploadedFile file);
}
