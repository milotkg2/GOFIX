package com.gofix.dto;

import com.gofix.model.ServiceItem;

import java.math.BigDecimal;

public record ServiceResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        String imageUrl,
        boolean active
) {
    public static ServiceResponse from(ServiceItem item) {
        return new ServiceResponse(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getPrice(),
                item.getImageUrl(),
                item.isActive()
        );
    }
}
