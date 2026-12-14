package com.eventpro.repository;

import com.eventpro.entity.Reservation;
import com.eventpro.entity.enums.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    Optional<Reservation> findByReference(String reference);
    List<Reservation> findByClientId(Long clientId);
    List<Reservation> findByStatutAndDateExpirationBefore(StatutReservation statut, LocalDateTime date);
}
