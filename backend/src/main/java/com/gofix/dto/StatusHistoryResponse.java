package com.gofix.dto;

import com.gofix.model.StatusHistory;
import com.gofix.model.enums.ReservationStatus;

import java.time.LocalDateTime;

public record StatusHistoryResponse(
        ReservationStatus status,
        LocalDateTime changedAt,
        String note
) {
    public static StatusHistoryResponse from(StatusHistory history) {
        return new StatusHistoryResponse(
                history.getStatus(),
                history.getChangedAt(),
                history.getNote()
        );
    }
}
