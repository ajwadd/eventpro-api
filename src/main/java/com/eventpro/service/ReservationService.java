package com.eventpro.service;

import com.eventpro.dto.request.ReservationItemRequest;
import com.eventpro.dto.request.ReservationRequest;
import com.eventpro.dto.response.ReservationResponse;
import com.eventpro.entity.*;
import com.eventpro.entity.enums.StatutEvenement;
import com.eventpro.entity.enums.StatutReservation;
import com.eventpro.exception.InsufficientStockException;
import com.eventpro.exception.ResourceNotFoundException;
import com.eventpro.exception.ValidationException;
import com.eventpro.mapper.ReservationMapper;
import com.eventpro.repository.CategorieBilletRepository;
import com.eventpro.repository.ClientRepository;
import com.eventpro.repository.EvenementRepository;
import com.eventpro.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CategorieBilletRepository categorieBilletRepository;
    private final ClientRepository clientRepository;
    private final EvenementRepository evenementRepository;
    private final PromoService promoService;
    private final ReservationMapper reservationMapper;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ReservationResponse createReservation(ReservationRequest request) {
        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable avec l'id: " + request.getClientId()));

        Evenement evenement = evenementRepository.findById(request.getEvenementId())
                .orElseThrow(() -> new ResourceNotFoundException("Événement introuvable avec l'id: " + request.getEvenementId()));

        if (evenement.getStatut() != StatutEvenement.PUBLISHED) {
            throw new ValidationException("Les réservations ne sont ouvertes que pour les événements publiés.");
        }

        LocalDateTime now = LocalDateTime.now();
        if (evenement.getDateOuvertureVente() != null && now.isBefore(evenement.getDateOuvertureVente())) {
            throw new ValidationException("La vente pour cet événement n'est pas encore ouverte.");
        }
        if (evenement.getDateClotureVente() != null && now.isAfter(evenement.getDateClotureVente())) {
            throw new ValidationException("La vente pour cet événement est déjà clôturée.");
        }

        Reservation reservation = Reservation.builder()
                .reference("RES-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .dateCreation(now)
                .dateExpiration(now.plusMinutes(10))
                .statut(StatutReservation.PENDING_PAYMENT)
                .client(client)
                .build();

        for (ReservationItemRequest item : request.getLignes()) {
            if (item.getQuantite() <= 0) {
                throw new ValidationException("La quantité de billets doit être supérieure à zéro.");
            }

            // Verrouillage pessimiste PESSIMISTIC_WRITE (SELECT ... FOR UPDATE)
            CategorieBillet categorie = categorieBilletRepository.findByIdWithLock(item.getCategorieId())
                    .orElseThrow(() -> new ResourceNotFoundException("Catégorie de billet introuvable: " + item.getCategorieId()));

            if (!categorie.getEvenement().getId().equals(evenement.getId())) {
                throw new ValidationException("La catégorie " + categorie.getNom() + " n'appartient pas à l'événement sélectionné.");
            }

            if (item.getQuantite() > categorie.getQuotaMaxParClient()) {
                throw new ValidationException("La quantité demandée (" + item.getQuantite() + ") dépasse le quota autorisé (" + categorie.getQuotaMaxParClient() + ") pour " + categorie.getNom());
            }

            // Calcul placesDisponibles = quantiteTotale - (placesReservees + placesVendues)
            if (!categorie.verifierStock(item.getQuantite())) {
                throw new InsufficientStockException("Il n'y a plus assez de places libres pour la catégorie : "
                        + categorie.getNom() + " (Disponibles : " + categorie.getPlacesDisponibles() + ", Demandées : " + item.getQuantite() + ")");
            }

            // Bloquer temporairement les places
            categorie.reserver(item.getQuantite());

            LigneReservation ligne = LigneReservation.builder()
                    .categorieBillet(categorie)
                    .quantite(item.getQuantite())
                    .prixUnitaire(categorie.getPrixUnitaire())
                    .build();
            ligne.calculerSousTotal();

            reservation.addLigne(ligne);
        }

        // Gestion du code promo éventuel
        if (request.getCodePromo() != null && !request.getCodePromo().trim().isEmpty()) {
            Promotion promo = promoService.validateAndGetPromo(request.getCodePromo(), null);
            reservation.setPromotion(promo);
        }

        reservation.calculerTotal();
        Reservation saved = reservationRepository.save(reservation);
        return reservationMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec l'id: " + reservationId));
        return reservationMapper.toDto(reservation);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservationByReference(String reference) {
        Reservation reservation = reservationRepository.findByReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec la référence: " + reference));
        return reservationMapper.toDto(reservation);
    }

    @Transactional
    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec l'id: " + reservationId));

        if (reservation.getStatut() == StatutReservation.CONFIRMED) {
            throw new ValidationException("Une réservation déjà confirmée ne peut pas être annulée directement sans procédure de remboursement.");
        }

        if (reservation.getStatut() == StatutReservation.PENDING_PAYMENT) {
            for (LigneReservation ligne : reservation.getLignes()) {
                CategorieBillet cat = ligne.getCategorieBillet();
                cat.libererReservation(ligne.getQuantite());
            }
            reservation.annuler();
        }
    }

    @Transactional
    public void expireReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec l'id: " + reservationId));

        if (reservation.getStatut() == StatutReservation.PENDING_PAYMENT) {
            for (LigneReservation ligne : reservation.getLignes()) {
                CategorieBillet cat = ligne.getCategorieBillet();
                cat.libererReservation(ligne.getQuantite());
            }
            reservation.expirer();
        }
    }
}
