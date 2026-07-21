package com.base.mums.commonsvc.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.commonsvc.domain.file.UploadedFile;
import com.base.mums.commonsvc.domain.file.UploadedFileRepository;
import com.base.mums.commonsvc.infrastructure.persistence.converter.UploadedFileConverter;
import com.base.mums.commonsvc.infrastructure.persistence.mapper.UploadedFileMapper;
import com.base.mums.commonsvc.infrastructure.persistence.po.UploadedFilePO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UploadedFileRepositoryImpl implements UploadedFileRepository {

    private final UploadedFileMapper uploadedFileMapper;
    private final UploadedFileConverter uploadedFileConverter;

    @Override
    public UploadedFile save(UploadedFile file) {
        UploadedFilePO po = uploadedFileConverter.toPO(file);
        if (po.getId() == null) {
            uploadedFileMapper.insert(po);
            po = uploadedFileMapper.selectById(po.getId());
        } else {
            uploadedFileMapper.updateById(po);
        }
        UploadedFile result = uploadedFileConverter.toDomain(po);
        if (po.getId() != null && result.getId() == null) {
            result.setId(po.getId());
        }
        return result;
    }

    @Override
    public Optional<UploadedFile> findById(Long id) {
        UploadedFilePO po = uploadedFileMapper.selectById(id);
        return Optional.ofNullable(uploadedFileConverter.toDomain(po));
    }

    @Override
    public List<UploadedFile> findByUploaderId(Long uploaderId) {
        LambdaQueryWrapper<UploadedFilePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UploadedFilePO::getUploaderId, uploaderId)
                .orderByDesc(UploadedFilePO::getCreateTime);
        List<UploadedFilePO> poList = uploadedFileMapper.selectList(wrapper);
        return uploadedFileConverter.toDomainList(poList);
    }

    @Override
    public int deleteById(Long id) {
        return uploadedFileMapper.deleteById(id);
    }
}
