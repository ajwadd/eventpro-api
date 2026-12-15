package com.eventpro.service;

import com.eventpro.dto.request.RefundRequest;
import com.eventpro.dto.response.RefundResponse;
import com.eventpro.entity.*;
import com.eventpro.entity.enums.StatutBillet;
import com.eventpro.entity.enums.StatutRemboursement;
import com.eventpro.entity.enums.StatutReservation;
import com.eventpro.exception.ResourceNotFoundException;
import com.eventpro.exception.ValidationException;
import com.eventpro.repository.BilletRepository;
import com.eventpro.repository.PaiementRepository;
import com.eventpro.repository.RemboursementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RefundService {

    private final PaiementRepository paiementRepository;
    private final RemboursementRepository remboursementRepository;
    private final BilletRepository billetRepository;

    @Transactional
    public RefundResponse requestRefund(Long paiementId, RefundRequest request) {
        Paiement paiement = paiementRepository.findById(paiementId)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement introuvable avec l'id: " + paiementId));

        Reservation reservation = paiement.getReservation();
        Evenement evenement = reservation.getLignes().get(0).getCategorieBillet().getEvenement();

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dateDebut = evenement.getDateDebut();

        // Règle 8 : Condition chronologique par rapport à dateDebut
        Duration delai = Duration.between(now, dateDebut);
        long heuresAvantEvenement = delai.toHours();

        if (heuresAvantEvenement < 48) {
            // Refus catégorique (< 48h)
            Remboursement rejet = Remboursement.builder()
                    .paiement(paiement)
                    .montant(paiement.getMontant())
                    .motif(request.getMotif() + " [Refusé: demande effectuée à moins de 48h de l'événement]")
                    .dateDemande(now)
                    .statut(StatutRemboursement.REJECTED)
                    .build();
            remboursementRepository.save(rejet);

            throw new ValidationException("Demande de remboursement refusée (0%) : le délai minimum de 48 heures avant l'événement n'est pas respecté (" + heuresAvantEvenement + "h restantes).");
        }

        // Accord 100% (>= 48h)
        Remboursement remboursement = Remboursement.builder()
                .paiement(paiement)
                .montant(paiement.getMontant())
                .motif(request.getMotif())
                .dateDemande(now)
                .statut(StatutRemboursement.APPROVED)
                .build();

        // 1. Invalidation des billets
        List<Billet> billets = billetRepository.findByLigneReservationReservationId(reservation.getId());
        for (Billet billet : billets) {
            billet.setStatut(StatutBillet.CANCELLED);
        }

        // 2. Restitution des places dans le stock vendable
        for (LigneReservation ligne : reservation.getLignes()) {
            CategorieBillet cat = ligne.getCategorieBillet();
            cat.annulerVente(ligne.getQuantite());
        }

        // 3. Statut de réservation
        reservation.setStatut(StatutReservation.REFUNDED);

        Remboursement saved = remboursementRepository.save(remboursement);

        return RefundResponse.builder()
                .id(saved.getId())
                .paiementId(paiement.getId())
                .montant(saved.getMontant())
                .motif(saved.getMotif())
                .dateDemande(saved.getDateDemande())
                .statut(saved.getStatut())
                .build();
    }
}
