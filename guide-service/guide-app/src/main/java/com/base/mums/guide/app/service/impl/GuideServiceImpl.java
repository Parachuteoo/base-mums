package com.base.mums.guide.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.guide.app.assembler.GuideAssembler;
import com.base.mums.guide.app.dto.GuideCreateCommand;
import com.base.mums.guide.app.dto.GuideDTO;
import com.base.mums.guide.app.dto.GuidePageQuery;
import com.base.mums.guide.app.dto.GuideUpdateCommand;
import com.base.mums.guide.app.dto.PageResult;
import com.base.mums.guide.app.service.GuideService;
import com.base.mums.guide.domain.guide.Guide;
import com.base.mums.guide.domain.guide.GuideRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class GuideServiceImpl implements GuideService {

    private final GuideRepository guideRepository;
    private final GuideAssembler guideAssembler;

    @Override
    @Transactional(readOnly = true)
    public PageResult<GuideDTO> findPage(GuidePageQuery q) {
        int pageNum = q.getPageNum() != null ? q.getPageNum() : 1;
        int pageSize = q.getPageSize() != null ? q.getPageSize() : 10;

        long total = guideRepository.count(q.getKeyword(), q.getStatus());
        List<Guide> list = guideRepository.findList(q.getKeyword(), q.getStatus(), pageNum, pageSize);
        List<GuideDTO> dtoList = guideAssembler.toDTOList(list);

        return PageResult.of(total, pageNum, pageSize, dtoList);
    }

    @Override
    @Transactional(readOnly = true)
    public GuideDTO findById(Long id) {
        Guide guide = guideRepository.findById(id);
        if (guide == null) {
            throw new BusinessException(400, "导游不存在");
        }
        return guideAssembler.toDTO(guide);
    }

    @Override
    public GuideDTO create(GuideCreateCommand cmd) {
        Guide guide = guideAssembler.toDomain(cmd);
        guide.setStatus(1); // 默认启用
        guide.setRating(BigDecimal.valueOf(5.0));
        guide.setReviewCount(0);
        guide = guideRepository.save(guide);
        log.info("导游创建成功: id={}, name={}", guide.getId(), guide.getName());
        return guideAssembler.toDTO(guide);
    }

    @Override
    public GuideDTO update(GuideUpdateCommand cmd) {
        Guide existing = guideRepository.findById(cmd.getId());
        if (existing == null) {
            throw new BusinessException(400, "导游不存在");
        }

        if (cmd.getName() != null) {
            existing.setName(cmd.getName());
        }
        if (cmd.getAvatar() != null) {
            existing.setAvatar(cmd.getAvatar());
        }
        if (cmd.getLanguages() != null) {
            existing.setLanguages(cmd.getLanguages());
        }
        if (cmd.getBio() != null) {
            existing.setBio(cmd.getBio());
        }
        if (cmd.getStatus() != null) {
            existing.setStatus(cmd.getStatus());
        }

        guideRepository.updateById(existing);
        return guideAssembler.toDTO(existing);
    }

    @Override
    public void delete(Long id) {
        Guide guide = guideRepository.findById(id);
        if (guide == null) {
            throw new BusinessException(400, "导游不存在");
        }
        guideRepository.deleteById(id);
        log.info("导游已删除: id={}, name={}", id, guide.getName());
    }

    @Override
    public GuideDTO updateStatus(Long id, Integer status) {
        Guide guide = guideRepository.findById(id);
        if (guide == null) {
            throw new BusinessException(400, "导游不存在");
        }
        guide.setStatus(status);
        guideRepository.updateById(guide);
        return guideAssembler.toDTO(guide);
    }
}
