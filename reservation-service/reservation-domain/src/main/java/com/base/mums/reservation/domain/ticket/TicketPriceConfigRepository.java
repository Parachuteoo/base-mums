package com.base.mums.reservation.domain.ticket;

import java.util.List;
import java.util.Optional;

public interface TicketPriceConfigRepository {

    TicketPriceConfig save(TicketPriceConfig config);

    Optional<TicketPriceConfig> findById(Long id);

    List<TicketPriceConfig> findByExhibitionId(Long exhibitionId);

    int updateById(TicketPriceConfig config);

    int deleteById(Long id);
}
