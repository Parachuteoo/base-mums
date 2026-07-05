package com.base.mums.guide.domain.appointment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GuideAppointment {

    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_CANCELLED = "CANCELLED";
    public static final String STATUS_COMPLETED = "COMPLETED";

    private Long id;
    private Long userId;
    private Long guideId;
    private Long scheduleId;
    private Long exhibitionId;
    private Long ticketId;
    private LocalDate appointDate;
    private String appointStatus;
    private String remark;

    public boolean canCancel() {
        return STATUS_CONFIRMED.equals(appointStatus);
    }

    public boolean canComplete() {
        return STATUS_CONFIRMED.equals(appointStatus);
    }

    public void cancel() {
        if (!canCancel()) {
            throw new IllegalStateException("Only CONFIRMED appointments can be cancelled. Current status: " + appointStatus);
        }
        this.appointStatus = STATUS_CANCELLED;
    }

    public void complete() {
        if (!canComplete()) {
            throw new IllegalStateException("Only CONFIRMED appointments can be completed. Current status: " + appointStatus);
        }
        this.appointStatus = STATUS_COMPLETED;
    }
}
