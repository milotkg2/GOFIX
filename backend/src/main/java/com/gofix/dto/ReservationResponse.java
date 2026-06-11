package com.gofix.dto;

import com.gofix.model.Reservation;
import com.gofix.model.enums.ReservationStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record ReservationResponse(
        Long id,
        String orderNumber,
        Long serviceId,
        String serviceName,
        Long userId,
        String userFullName,
        String userEmail,
        LocalDate scheduledDate,
        LocalTime scheduledTime,
        String deviceModel,
        String problemDescription,
        ReservationStatus status,
        LocalDateTime createdAt
) {
    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getOrderNumber(),
                reservation.getServiceItem().getId(),
                reservation.getServiceItem().getName(),
                reservation.getUser().getId(),
                reservation.getUser().getFullName(),
                reservation.getUser().getEmail(),
                reservation.getScheduledDate(),
                reservation.getScheduledTime(),
                reservation.getDeviceModel(),
                reservation.getProblemDescription(),
                reservation.getStatus(),
                reservation.getCreatedAt()
        );
    }
}
