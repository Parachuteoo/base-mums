package com.base.mums.guide.domain.gateway;

import java.time.LocalDate;
import java.time.LocalTime;

/** Validates that a guide appointment is covered by the user's unused admission ticket. */
public interface GuideAdmissionGateway {

    Long requireEligibleTicket(String ticketNo, Long userId, Long exhibitionId,
                               LocalDate scheduleDate, LocalTime startTime, LocalTime endTime);
}
