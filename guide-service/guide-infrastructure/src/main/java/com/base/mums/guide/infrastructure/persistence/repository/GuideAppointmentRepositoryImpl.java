package com.base.mums.guide.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.mums.guide.domain.appointment.GuideAppointment;
import com.base.mums.guide.domain.appointment.GuideAppointmentRepository;
import com.base.mums.guide.infrastructure.persistence.converter.GuideAppointmentConverter;
import com.base.mums.guide.infrastructure.persistence.mapper.GuideAppointmentMapper;
import com.base.mums.guide.infrastructure.persistence.po.GuideAppointmentPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GuideAppointmentRepositoryImpl implements GuideAppointmentRepository {

    private final GuideAppointmentMapper guideAppointmentMapper;
    private final GuideAppointmentConverter guideAppointmentConverter;

    @Override
    public GuideAppointment save(GuideAppointment appointment) {
        GuideAppointmentPO po = guideAppointmentConverter.toPO(appointment);
        // 防御：确保 exhibitionId 不为 null（MapStruct 可能漏映射继承字段）
        if (po.getExhibitionId() == null && appointment.getExhibitionId() != null) {
            po.setExhibitionId(appointment.getExhibitionId());
        }
        if (po.getId() == null) {
            guideAppointmentMapper.insert(po);
            po = guideAppointmentMapper.selectById(po.getId());
        } else {
            guideAppointmentMapper.updateById(po);
        }
        GuideAppointment result = guideAppointmentConverter.toDomain(po);
        if (po.getId() != null && result.getId() == null) result.setId(po.getId());
        return result;
    }

    @Override
    public GuideAppointment findById(Long id) {
        GuideAppointmentPO po = guideAppointmentMapper.selectById(id);
        return guideAppointmentConverter.toDomain(po);
    }

    @Override
    public List<GuideAppointment> findByUserId(Long userId) {
        LambdaQueryWrapper<GuideAppointmentPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GuideAppointmentPO::getUserId, userId);
        wrapper.orderByDesc(GuideAppointmentPO::getCreateTime);
        List<GuideAppointmentPO> poList = guideAppointmentMapper.selectList(wrapper);
        return guideAppointmentConverter.toDomainList(poList);
    }

    @Override
    public List<GuideAppointment> findByGuideId(Long guideId) {
        LambdaQueryWrapper<GuideAppointmentPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GuideAppointmentPO::getGuideId, guideId);
        wrapper.orderByDesc(GuideAppointmentPO::getCreateTime);
        List<GuideAppointmentPO> poList = guideAppointmentMapper.selectList(wrapper);
        return guideAppointmentConverter.toDomainList(poList);
    }

    @Override
    public List<GuideAppointment> findByDate(LocalDate appointDate) {
        LambdaQueryWrapper<GuideAppointmentPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GuideAppointmentPO::getAppointDate, appointDate);
        wrapper.orderByDesc(GuideAppointmentPO::getCreateTime);
        List<GuideAppointmentPO> poList = guideAppointmentMapper.selectList(wrapper);
        return guideAppointmentConverter.toDomainList(poList);
    }

    @Override
    public int updateStatus(Long id, String newStatus) {
        LambdaUpdateWrapper<GuideAppointmentPO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(GuideAppointmentPO::getId, id)
                .set(GuideAppointmentPO::getAppointStatus, newStatus);
        return guideAppointmentMapper.update(new GuideAppointmentPO(), wrapper);
    }

    @Override
    public int deleteById(Long id) {
        return guideAppointmentMapper.deleteById(id);
    }
}
