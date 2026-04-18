package com.rlconsultores.jarodriguez.reservation.service;

import com.rlconsultores.jarodriguez.reservation.entity.Reservation;
import com.rlconsultores.jarodriguez.reservation.entity.ReservationStatus;
import com.rlconsultores.jarodriguez.reservation.exception.BusinessRuleViolationException;
import com.rlconsultores.jarodriguez.reservation.repository.ReservationRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
@Transactional
public class ReservationService {

    private final ReservationRepository reservationRepository;

    @Transactional(readOnly = true)
    public List<Reservation> listAllReservations() {
        return reservationRepository.findAll();
    }

    public Reservation createReservation(Reservation reservation) {
        if (reservationRepository.existsByDateAndTimeAndStatus(
                reservation.getDate(), reservation.getTime(), ReservationStatus.ACTIVE)) {
            throw new BusinessRuleViolationException(
                    "There is already an active reservation for this date and time.");
        }
        reservation.setStatus(ReservationStatus.ACTIVE);
        return reservationRepository.save(reservation);
    }

    public void cancelReservation(Long id) {
        Reservation reservation =
                reservationRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new BusinessRuleViolationException(
                                                "Reservation not found with id: " + id));
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new BusinessRuleViolationException(
                    "Reservation is already cancelled.");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }
}
