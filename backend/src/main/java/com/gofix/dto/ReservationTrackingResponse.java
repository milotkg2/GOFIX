package com.gofix.dto;

import java.util.List;

public record ReservationTrackingResponse(
        ReservationResponse reservation,
        List<StatusHistoryResponse> history
) {
}
