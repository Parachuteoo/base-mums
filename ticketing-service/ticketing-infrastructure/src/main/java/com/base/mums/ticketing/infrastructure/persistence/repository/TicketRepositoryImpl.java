package com.base.mums.ticketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.mums.ticketing.domain.ticket.Ticket;
import com.base.mums.ticketing.domain.ticket.TicketRepository;
import com.base.mums.ticketing.infrastructure.persistence.converter.TicketConverter;
import com.base.mums.ticketing.infrastructure.persistence.mapper.TicketMapper;
import com.base.mums.ticketing.infrastructure.persistence.po.TicketPO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TicketRepositoryImpl implements TicketRepository {

    private final TicketMapper mapper;
    private final TicketConverter converter;

    @Override
    public Ticket save(Ticket ticket) {
        TicketPO po = converter.toPO(ticket);
        if (po.getId() == null) { mapper.insert(po); } else { mapper.updateById(po); }
        return converter.toDomain(po);
    }

    @Override public Optional<Ticket> findById(Long id) {
        return Optional.ofNullable(converter.toDomain(mapper.selectById(id)));
    }

    @Override public Optional<Ticket> findByTicketNo(String ticketNo) {
        LambdaQueryWrapper<TicketPO> w = new LambdaQueryWrapper<>();
        w.eq(TicketPO::getTicketNo, ticketNo);
        return Optional.ofNullable(converter.toDomain(mapper.selectOne(w)));
    }

    @Override public List<Ticket> findByOrderId(Long orderId) {
        LambdaQueryWrapper<TicketPO> w = new LambdaQueryWrapper<>();
        w.eq(TicketPO::getOrderId, orderId);
        return converter.toDomainList(mapper.selectList(w));
    }

    @Override public List<Ticket> findByOrderNo(String orderNo) {
        LambdaQueryWrapper<TicketPO> w = new LambdaQueryWrapper<>();
        w.eq(TicketPO::getOrderNo, orderNo);
        return converter.toDomainList(mapper.selectList(w));
    }

    @Override public List<Ticket> findByUserId(Long userId) {
        LambdaQueryWrapper<TicketPO> w = new LambdaQueryWrapper<>();
        w.eq(TicketPO::getUserId, userId).orderByDesc(TicketPO::getCreateTime);
        return converter.toDomainList(mapper.selectList(w));
    }

    @Override public void batchSave(List<Ticket> tickets) {
        if (tickets != null && !tickets.isEmpty()) {
            List<TicketPO> poList = converter.toPOList(tickets);
            mapper.batchInsert(poList);
        }
    }

    @Override public int batchUpdateVerifyStatus(List<Long> ids, String verifyStatus) {
        if (ids == null || ids.isEmpty()) return 0;
        int count = 0;
        for (Long id : ids) {
            TicketPO po = new TicketPO();
            po.setId(id); po.setVerifyStatus(verifyStatus);
            count += mapper.updateById(po);
        }
        return count;
    }

    @Override public int batchUpdateByVerifyStatus(List<String> ticketNos, String verifyStatus, String deviceId) {
        if (ticketNos == null || ticketNos.isEmpty()) return 0;
        return mapper.batchUpdateByVerifyStatus(ticketNos, verifyStatus, deviceId);
    }

    @Override
    public boolean markVerifiedIfUnused(String ticketNo, String deviceId) {
        return mapper.markVerifiedIfUnused(ticketNo, deviceId) == 1;
    }

    @Override public List<Ticket> findUnusedByOrderId(Long orderId) {
        LambdaQueryWrapper<TicketPO> w = new LambdaQueryWrapper<>();
        w.eq(TicketPO::getOrderId, orderId).eq(TicketPO::getVerifyStatus, "UNUSED");
        return converter.toDomainList(mapper.selectList(w));
    }
}
