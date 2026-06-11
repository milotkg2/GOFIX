package com.gofix.dto;

import java.time.LocalTime;
import java.util.List;

public record AvailabilityResponse(
        String date,
        List<LocalTime> availableSlots
) {
}
