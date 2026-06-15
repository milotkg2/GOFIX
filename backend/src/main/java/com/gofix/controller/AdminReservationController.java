package com.gofix.controller;

import com.gofix.dto.ReservationResponse;
import com.gofix.dto.ReservationTrackingResponse;
import com.gofix.dto.UpdateReservationStatusRequest;
import com.gofix.model.enums.ReservationStatus;
import com.gofix.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/reservations")
public class AdminReservationController {

    private final ReservationService reservationService;

    public AdminReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public ResponseEntity<List<ReservationResponse>> listReservations(
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(reservationService.getAdminReservations(status, search));
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<ReservationResponse> accept(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.accept(id));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ReservationResponse> reject(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.reject(id));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ReservationResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReservationStatusRequest request
    ) {
        return ResponseEntity.ok(reservationService.updateStatus(id, request.status()));
    }

    @GetMapping("/{id}/tracking")
    public ResponseEntity<ReservationTrackingResponse> getTracking(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.getTracking(id));
    }
}
