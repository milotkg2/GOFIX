package com.gofix.controller;

import com.gofix.dto.AvailabilityResponse;
import com.gofix.dto.CreateReservationRequest;
import com.gofix.dto.ReservationResponse;
import com.gofix.dto.ReservationTrackingResponse;
import com.gofix.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/availability")
    public ResponseEntity<AvailabilityResponse> getAvailability(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(reservationService.getAvailability(date));
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> create(@Valid @RequestBody CreateReservationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationService.create(request));
    }

    @GetMapping("/my")
    public ResponseEntity<List<ReservationResponse>> getMyReservations() {
        return ResponseEntity.ok(reservationService.getMyReservations());
    }

    @GetMapping("/{id}/tracking")
    public ResponseEntity<ReservationTrackingResponse> getTracking(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.getTracking(id));
    }

    @GetMapping("/tracking")
    public ResponseEntity<ReservationTrackingResponse> getTrackingByOrderNumber(
            @RequestParam String orderNumber
    ) {
        return ResponseEntity.ok(reservationService.getTrackingByOrderNumber(orderNumber));
    }
}
