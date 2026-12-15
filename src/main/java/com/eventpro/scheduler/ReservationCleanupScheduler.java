package com.eventpro.scheduler;

import com.eventpro.entity.CategorieBillet;
import com.eventpro.entity.LigneReservation;
import com.eventpro.entity.Reservation;
import com.eventpro.entity.enums.StatutReservation;
import com.eventpro.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReservationCleanupScheduler {

    private final ReservationRepository reservationRepository;

    /**
     * Exécuté toutes les 30 secondes pour détecter les réservations non payées après 10 minutes
     */
    @Scheduled(fixedDelay = 30000)
    @Transactional
    public void cleanupExpiredReservations() {
        LocalDateTime now = LocalDateTime.now();
        List<Reservation> expiredReservations = reservationRepository.findByStatutAndDateExpirationBefore(
                StatutReservation.PENDING_PAYMENT,
                now
        );

        if (!expiredReservations.isEmpty()) {
            log.info("Traitement de {} réservation(s) expirée(s)...", expiredReservations.size());
            for (Reservation res : expiredReservations) {
                for (LigneReservation ligne : res.getLignes()) {
                    CategorieBillet cat = ligne.getCategorieBillet();
                    cat.libererReservation(ligne.getQuantite());
                    log.info("Libération de {} place(s) pour la catégorie '{}' (Réservation ref: {})",
                            ligne.getQuantite(), cat.getNom(), res.getReference());
                }
                res.expirer();
            }
            reservationRepository.saveAll(expiredReservations);
        }
    }
}
