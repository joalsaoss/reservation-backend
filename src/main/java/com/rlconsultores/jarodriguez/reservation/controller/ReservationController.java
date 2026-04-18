package com.rlconsultores.jarodriguez.reservation.controller;

import com.rlconsultores.jarodriguez.reservation.entity.Reservation;
import com.rlconsultores.jarodriguez.reservation.exception.BusinessRuleViolationException;
import com.rlconsultores.jarodriguez.reservation.service.ReservationService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reservas")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @GetMapping
    public ResponseEntity<List<Reservation>> listReservations() {
        return ResponseEntity.ok(reservationService.listAllReservations());
    }

    @PostMapping
    public ResponseEntity<Reservation> createReservation(@RequestBody CreateReservationRequest request) {
        Reservation reservation = new Reservation();
        reservation.setClientName(request.clientName());
        reservation.setDate(request.date());
        reservation.setTime(request.time());
        reservation.setService(request.service());
        reservationService.createReservation(reservation);
        return ResponseEntity.status(HttpStatus.CREATED).body(reservation);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(BusinessRuleViolationException.class)
    public ResponseEntity<ErrorResponse> handleBusinessRuleViolation(BusinessRuleViolationException ex) {
        HttpStatus status =
                ex.getMessage() != null && ex.getMessage().startsWith("Reservation not found")
                        ? HttpStatus.NOT_FOUND
                        : HttpStatus.CONFLICT;
        return ResponseEntity.status(status).body(new ErrorResponse(ex.getMessage()));
    }

    public record CreateReservationRequest(
            String clientName, LocalDate date, LocalTime time, String service) {}

    public record ErrorResponse(String message) {}
}
