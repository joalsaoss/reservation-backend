package com.rlconsultores.jarodriguez.reservation.repository;

import com.rlconsultores.jarodriguez.reservation.entity.Reservation;
import com.rlconsultores.jarodriguez.reservation.entity.ReservationStatus;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByDateAndTimeAndStatus(LocalDate date, LocalTime time, ReservationStatus status);
}
