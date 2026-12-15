package com.eventpro.service;

import com.eventpro.dto.request.CategoryCreateRequest;
import com.eventpro.dto.request.EventCreateRequest;
import com.eventpro.dto.response.EventResponse;
import com.eventpro.entity.Billet;
import com.eventpro.entity.CategorieBillet;
import com.eventpro.entity.Evenement;
import com.eventpro.entity.Organisateur;
import com.eventpro.entity.enums.StatutBillet;
import com.eventpro.entity.enums.StatutEvenement;
import com.eventpro.exception.ResourceNotFoundException;
import com.eventpro.exception.ValidationException;
import com.eventpro.mapper.EventMapper;
import com.eventpro.repository.BilletRepository;
import com.eventpro.repository.EvenementRepository;
import com.eventpro.repository.OrganisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EvenementRepository evenementRepository;
    private final OrganisateurRepository organisateurRepository;
    private final BilletRepository billetRepository;
    private final EventMapper eventMapper;

    @Transactional
    public EventResponse createEvent(EventCreateRequest request) {
        if (request.getDateDebut().isAfter(request.getDateFin())) {
            throw new ValidationException("La date de début doit être antérieure à la date de fin.");
        }
        if (request.getDateOuvertureVente() != null && request.getDateClotureVente() != null) {
            if (request.getDateOuvertureVente().isAfter(request.getDateClotureVente())) {
                throw new ValidationException("La date d'ouverture des ventes doit précéder la date de clôture.");
            }
        }

        Organisateur organisateur = organisateurRepository.findById(request.getOrganisateurId())
                .orElseThrow(() -> new ResourceNotFoundException("Organisateur introuvable avec l'id: " + request.getOrganisateurId()));

        Evenement evenement = eventMapper.toEntity(request);
        evenement.setOrganisateur(organisateur);
        evenement.setStatut(StatutEvenement.DRAFT);

        int totalCapacite = request.getCapacite();
        evenement.setCapacite(totalCapacite);

        if (request.getCategories() != null && !request.getCategories().isEmpty()) {
            int nbCategories = request.getCategories().size();
            boolean autoDivide = request.getCategories().stream().allMatch(c -> c.getQuantiteTotale() <= 0);

            if (autoDivide) {
                // Division équitable automatique de la capacité globale de l'événement entre les catégories
                int placesParCategorie = totalCapacite / nbCategories;
                int reste = totalCapacite % nbCategories;

                for (int i = 0; i < nbCategories; i++) {
                    CategoryCreateRequest catReq = request.getCategories().get(i);
                    CategorieBillet cat = eventMapper.toCategoryEntity(catReq);
                    int quantite = placesParCategorie + (i == nbCategories - 1 ? reste : 0);
                    cat.setQuantiteTotale(quantite);
                    evenement.addCategorie(cat);
                }
            } else {
                // Validation stricte : la somme des catégories ne doit pas dépasser la capacité totale de l'événement
                int sommePlaces = request.getCategories().stream().mapToInt(CategoryCreateRequest::getQuantiteTotale).sum();
                if (sommePlaces > totalCapacite) {
                    throw new ValidationException("La somme des places attribuées aux catégories (" + sommePlaces
                            + ") dépasse la capacité totale de l'événement (" + totalCapacite + ").");
                }

                request.getCategories().forEach(catReq -> {
                    CategorieBillet cat = eventMapper.toCategoryEntity(catReq);
                    evenement.addCategorie(cat);
                });
            }
        }

        Evenement saved = evenementRepository.save(evenement);
        return eventMapper.toDto(saved);
    }

    @Transactional
    public EventResponse publishEvent(Long eventId) {
        Evenement evenement = evenementRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Événement introuvable avec l'id: " + eventId));

        if (evenement.getStatut() == StatutEvenement.CANCELLED) {
            throw new ValidationException("Impossible de publier un événement annulé.");
        }

        evenement.publier();
        return eventMapper.toDto(evenement);
    }

    @Transactional
    public EventResponse cancelEvent(Long eventId) {
        Evenement evenement = evenementRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Événement introuvable avec l'id: " + eventId));

        evenement.annuler();

        // Règle 8 : Annulation par l'organisateur -> 100% automatique, tous les acheteurs remboursés, billets invalidés
        List<Billet> billets = billetRepository.findByCategorieBilletEvenementId(eventId);
        for (Billet billet : billets) {
            billet.setStatut(StatutBillet.CANCELLED);
        }

        // Restituer les places
        for (CategorieBillet cat : evenement.getCategories()) {
            cat.setPlacesVendues(0);
            cat.setPlacesReservees(0);
        }

        return eventMapper.toDto(evenement);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getPublishedEvents() {
        return evenementRepository.findByStatut(StatutEvenement.PUBLISHED).stream()
                .map(eventMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EventResponse getEventById(Long eventId) {
        Evenement evenement = evenementRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Événement introuvable avec l'id: " + eventId));
        return eventMapper.toDto(evenement);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getEventSalesStatistics(Long eventId) {
        Evenement evenement = evenementRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Événement introuvable avec l'id: " + eventId));

        int totalPlaces = 0;
        int totalVendues = 0;
        int totalReservees = 0;
        BigDecimal totalChiffreAffaires = BigDecimal.ZERO;

        for (CategorieBillet cat : evenement.getCategories()) {
            totalPlaces += cat.getQuantiteTotale();
            totalVendues += cat.getPlacesVendues();
            totalReservees += cat.getPlacesReservees();
            totalChiffreAffaires = totalChiffreAffaires.add(
                    cat.getPrixUnitaire().multiply(BigDecimal.valueOf(cat.getPlacesVendues()))
            );
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("eventId", eventId);
        stats.put("titre", evenement.getTitre());
        stats.put("capaciteTotale", totalPlaces);
        stats.put("totalBilletsVendus", totalVendues);
        stats.put("totalBilletsReserves", totalReservees);
        stats.put("chiffreAffairesMAD", totalChiffreAffaires);
        return stats;
    }
}
