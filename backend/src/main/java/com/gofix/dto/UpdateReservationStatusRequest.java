package com.gofix.dto;

import com.gofix.model.enums.ReservationStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateReservationStatusRequest(
        @NotNull(message = "El estado es obligatorio")
        ReservationStatus status
) {
}
