package com.gofix.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ServiceRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 120, message = "El nombre debe tener entre 2 y 120 caracteres")
        String name,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(min = 5, max = 500, message = "La descripción debe tener entre 5 y 500 caracteres")
        String description,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
        BigDecimal price,

        @Size(max = 500, message = "La URL de imagen no puede superar 500 caracteres")
        String imageUrl,

        Boolean active
) {
}
