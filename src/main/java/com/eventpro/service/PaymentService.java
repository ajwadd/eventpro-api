package com.eventpro.service;

import com.eventpro.dto.request.PaymentRequest;
import com.eventpro.dto.response.PaymentResponse;
import com.eventpro.entity.*;
import com.eventpro.entity.enums.StatutBillet;
import com.eventpro.entity.enums.StatutPaiement;
import com.eventpro.entity.enums.StatutReservation;
import com.eventpro.exception.IdempotencyConflictException;
import com.eventpro.exception.ReservationExpiredException;
import com.eventpro.exception.ResourceNotFoundException;
import com.eventpro.exception.ValidationException;
import com.eventpro.mapper.PaymentMapper;
import com.eventpro.repository.BilletRepository;
import com.eventpro.repository.PaiementRepository;
import com.eventpro.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaiementRepository paiementRepository;
    private final ReservationRepository reservationRepository;
    private final BilletRepository billetRepository;
    private final ReservationService reservationService;
    private final PaymentMapper paymentMapper;

    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        // 1. Vérification d'idempotence
        Optional<Paiement> existingPaymentOpt = paiementRepository.findByReference(request.getIdempotencyKey());
        if (existingPaymentOpt.isPresent()) {
            Paiement existingPayment = existingPaymentOpt.get();
            if (existingPayment.getReservation().getId().equals(request.getReservationId())
                    && existingPayment.getMontant().compareTo(request.getMontant()) == 0) {
                return paymentMapper.toDto(existingPayment);
            } else {
                throw new IdempotencyConflictException("La même clé de paiement est réutilisée avec un panier différent.");
            }
        }

        // 2. Recherche et contrôle de la réservation
        Reservation reservation = reservationRepository.findById(request.getReservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec l'id: " + request.getReservationId()));

        LocalDateTime now = LocalDateTime.now();

        // Contrôle d'expiration à 10 minutes
        if (reservation.getStatut() == StatutReservation.EXPIRED
                || now.isAfter(reservation.getDateExpiration())) {
            if (reservation.getStatut() == StatutReservation.PENDING_PAYMENT) {
                reservationService.expireReservation(reservation.getId());
            }
            throw new ReservationExpiredException("Le paiement arrive trop tard : les 10 minutes sont déjà écoulées.");
        }

        if (reservation.getStatut() != StatutReservation.PENDING_PAYMENT) {
            throw new ValidationException("La réservation ne peut pas être payée dans son statut actuel: " + reservation.getStatut());
        }

        // 3. Vérification de la cohérence du montant
        if (request.getMontant().compareTo(reservation.getMontantTotal()) != 0) {
            throw new ValidationException("Le montant du paiement (" + request.getMontant()
                    + ") ne correspond pas au montant total attendu (" + reservation.getMontantTotal() + ").");
        }

        // 4. Passage des places de réservées à vendues
        for (LigneReservation ligne : reservation.getLignes()) {
            CategorieBillet cat = ligne.getCategorieBillet();
            cat.validerVente(ligne.getQuantite());
        }

        // 5. Création et confirmation du Paiement
        Paiement paiement = Paiement.builder()
                .reference(request.getIdempotencyKey())
                .montant(request.getMontant())
                .datePaiement(now)
                .statut(StatutPaiement.SUCCESS)
                .reservation(reservation)
                .build();

        reservation.confirmer();
        reservation.setPaiement(paiement);

        if (reservation.getPromotion() != null) {
            reservation.getPromotion().incrementerUtilisation();
        }

        Paiement savedPayment = paiementRepository.save(paiement);

        // 6. Génération unitaire des billets électroniques (statut VALID)
        for (LigneReservation ligne : reservation.getLignes()) {
            for (int i = 0; i < ligne.getQuantite(); i++) {
                Billet billet = Billet.builder()
                        .code("TKT-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase())
                        .dateEmission(now)
                        .statut(StatutBillet.VALID)
                        .ligneReservation(ligne)
                        .categorieBillet(ligne.getCategorieBillet())
                        .build();
                billetRepository.save(billet);
            }
        }

        return paymentMapper.toDto(savedPayment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByReference(String reference) {
        Paiement paiement = paiementRepository.findByReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement introuvable pour la référence: " + reference));
        return paymentMapper.toDto(paiement);
    }
}
