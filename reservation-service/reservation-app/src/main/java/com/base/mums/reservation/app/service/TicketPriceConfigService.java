package com.base.mums.reservation.app.service;

import com.base.mums.reservation.app.dto.TicketPriceConfigCreateCommand;
import com.base.mums.reservation.app.dto.TicketPriceConfigDTO;

import java.util.List;

public interface TicketPriceConfigService {

    TicketPriceConfigDTO create(TicketPriceConfigCreateCommand cmd);

    TicketPriceConfigDTO update(Long id, TicketPriceConfigCreateCommand cmd);

    List<TicketPriceConfigDTO> findByExhibition(Long exhibitionId);

    TicketPriceConfigDTO findById(Long id);

    void delete(Long id);
}
