package com.gofix.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateReservationRequest(
        @NotNull(message = "El servicio es obligatorio")
        Long serviceId,

        @NotNull(message = "La fecha es obligatoria")
        @FutureOrPresent(message = "La fecha no puede ser anterior a hoy")
        LocalDate scheduledDate,

        @NotNull(message = "La hora es obligatoria")
        LocalTime scheduledTime,

        @NotBlank(message = "El modelo del dispositivo es obligatorio")
        @Size(min = 2, max = 120, message = "El modelo debe tener entre 2 y 120 caracteres")
        String deviceModel,

        @NotBlank(message = "La descripción del problema es obligatoria")
        @Size(min = 5, max = 1000, message = "La descripción debe tener entre 5 y 1000 caracteres")
        String problemDescription
) {
}
