package com.eventpro.repository;

import com.eventpro.entity.Billet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BilletRepository extends JpaRepository<Billet, Long> {
    Optional<Billet> findByCode(String code);
    List<Billet> findByLigneReservationReservationId(Long reservationId);
    List<Billet> findByCategorieBilletEvenementId(Long evenementId);
}
