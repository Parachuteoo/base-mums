package com.base.mums.reservation.app.service;

import com.base.mums.reservation.app.dto.TicketPriceConfigCreateCommand;
import com.base.mums.reservation.app.dto.TicketPriceConfigDTO;
import com.base.mums.reservation.app.dto.TicketPriceConfigUpdateCommand;

import java.util.List;

public interface TicketPriceConfigService {

    TicketPriceConfigDTO create(TicketPriceConfigCreateCommand cmd);

    TicketPriceConfigDTO update(Long id, TicketPriceConfigUpdateCommand cmd);

    List<TicketPriceConfigDTO> findByExhibition(Long exhibitionId, boolean includeDisabled);

    TicketPriceConfigDTO findById(Long id);

    void updateStatus(Long id, Integer status);

    void delete(Long id);
}
