package com.base.mums.exhibition.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.exhibition.app.assembler.ExhibitionAssembler;
import com.base.mums.exhibition.app.dto.*;
import com.base.mums.exhibition.app.service.ExhibitionService;
import com.base.mums.exhibition.domain.exhibition.Exhibition;
import com.base.mums.exhibition.domain.exhibition.ExhibitionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ExhibitionServiceImpl implements ExhibitionService {

    private final ExhibitionRepository exhibitionRepository;
    private final ExhibitionAssembler exhibitionAssembler;

    @Override
    @Transactional(readOnly = true)
    public PageResult<ExhibitionDTO> findPage(ExhibitionPageQuery q) {
        int pageNum = q.getPageNum() != null ? q.getPageNum() : 1;
        int pageSize = q.getPageSize() != null ? q.getPageSize() : 10;

        long total = exhibitionRepository.count(q.getKeyword(), q.getStatus());
        List<Exhibition> list = exhibitionRepository.findList(q.getKeyword(), q.getStatus(),
                (long) pageNum, (long) pageSize);
        List<ExhibitionDTO> dtoList = exhibitionAssembler.toDTOList(list);

        return PageResult.of(total, pageNum, pageSize, dtoList);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExhibitionDTO> findPublished() {
        List<Exhibition> list = exhibitionRepository.findPublished();
        return exhibitionAssembler.toDTOList(list);
    }

    @Override
    @Transactional(readOnly = true)
    public ExhibitionDTO findById(Long id) {
        Exhibition exhibition = exhibitionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(400, "展览不存在"));
        return exhibitionAssembler.toDTO(exhibition);
    }

    @Override
    public ExhibitionDTO create(ExhibitionCreateCommand cmd) {
        if (exhibitionRepository.existsByCode(cmd.getExhibitionCode())) {
            throw new BusinessException(400, "展览编码已存在");
        }

        if (cmd.getEndDate().isBefore(cmd.getStartDate())) {
            throw new BusinessException(400, "结束日期不能早于开始日期");
        }

        Exhibition exhibition = exhibitionAssembler.toDomain(cmd);
        exhibition.setStatus(0); // 默认草稿
        exhibition = exhibitionRepository.save(exhibition);
        log.info("展览创建成功: code={}, name={}", exhibition.getExhibitionCode(), exhibition.getExhibitionName());
        return exhibitionAssembler.toDTO(exhibition);
    }

    @Override
    public ExhibitionDTO update(ExhibitionUpdateCommand cmd) {
        if (cmd.getId() == null) {
            throw new BusinessException(400, "展览ID不能为空");
        }
        Exhibition existing = exhibitionRepository.findById(cmd.getId())
                .orElseThrow(() -> new BusinessException(400, "展览不存在"));

        LocalDate finalStartDate = cmd.getStartDate() != null ? cmd.getStartDate() : existing.getStartDate();
        LocalDate finalEndDate = cmd.getEndDate() != null ? cmd.getEndDate() : existing.getEndDate();
        validateDateRange(finalStartDate, finalEndDate);

        if (cmd.getExhibitionName() != null) {
            existing.setExhibitionName(cmd.getExhibitionName().trim());
        }
        if (cmd.getDescription() != null) {
            existing.setDescription(cmd.getDescription());
        }
        if (cmd.getStartDate() != null) {
            existing.setStartDate(cmd.getStartDate());
        }
        if (cmd.getEndDate() != null) {
            existing.setEndDate(cmd.getEndDate());
        }
        if (cmd.getPosterUrl() != null) {
            existing.setPosterUrl(cmd.getPosterUrl());
        }
        if (cmd.getOrganizer() != null) {
            existing.setOrganizer(cmd.getOrganizer());
        }
        if (cmd.getVenue() != null) {
            existing.setVenue(cmd.getVenue());
        }
        exhibitionRepository.updateById(existing);
        return exhibitionAssembler.toDTO(existing);
    }

    @Override
    public void delete(Long id) {
        Exhibition exhibition = exhibitionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(400, "展览不存在"));
        if (exhibition.isPublishable()) {
            throw new BusinessException(400, "展出中的展览请先闭展后再删除");
        }
        exhibitionRepository.deleteById(id);
        log.info("展览已删除: id={}, name={}", id, exhibition.getExhibitionName());
    }

    @Override
    public ExhibitionDTO publish(Long id) {
        Exhibition exhibition = exhibitionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(400, "展览不存在"));

        if (!exhibition.isDraft()) {
            throw new BusinessException(400, "只有草稿状态的展览可以发布");
        }
        if (exhibition.getEndDate().isBefore(LocalDate.now())) {
            throw new BusinessException(400, "展览已超过结束日期，请先调整展期");
        }

        exhibition.setStatus(1);
        exhibitionRepository.updateById(exhibition);
        log.info("展览已发布: id={}, name={}", id, exhibition.getExhibitionName());
        return exhibitionAssembler.toDTO(exhibition);
    }

    @Override
    public ExhibitionDTO close(Long id) {
        Exhibition exhibition = exhibitionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(400, "展览不存在"));

        if (!exhibition.isPublishable()) {
            throw new BusinessException(400, "只有展出中的展览可以闭展");
        }

        exhibition.setStatus(2);
        exhibitionRepository.updateById(exhibition);
        log.info("展览已关闭: id={}, name={}", id, exhibition.getExhibitionName());
        return exhibitionAssembler.toDTO(exhibition);
    }

    @Override
    public ExhibitionDTO reopen(Long id) {
        Exhibition exhibition = exhibitionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(400, "展览不存在"));

        if (!exhibition.isClosed()) {
            throw new BusinessException(400, "只有已闭展的展览可以重新开放");
        }
        if (exhibition.getEndDate().isBefore(LocalDate.now())) {
            throw new BusinessException(400, "请先调整展览结束日期，再重新开放");
        }

        exhibition.setStatus(1);
        exhibitionRepository.updateById(exhibition);
        log.info("展览已重新开放: id={}, name={}", id, exhibition.getExhibitionName());
        return exhibitionAssembler.toDTO(exhibition);
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new BusinessException(400, "展览日期不能为空");
        }
        if (endDate.isBefore(startDate)) {
            throw new BusinessException(400, "结束日期不能早于开始日期");
        }
    }
}
