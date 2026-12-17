package com.eventpro.service;

import com.eventpro.dto.request.RefundRequest;
import com.eventpro.dto.response.RefundResponse;
import com.eventpro.entity.*;
import com.eventpro.entity.enums.StatutBillet;
import com.eventpro.entity.enums.StatutRemboursement;
import com.eventpro.entity.enums.StatutReservation;
import com.eventpro.exception.ValidationException;
import com.eventpro.repository.BilletRepository;
import com.eventpro.repository.PaiementRepository;
import com.eventpro.repository.RemboursementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefundServiceTest {

    @Mock
    private PaiementRepository paiementRepository;
    @Mock
    private RemboursementRepository remboursementRepository;
    @Mock
    private BilletRepository billetRepository;

    @InjectMocks
    private RefundService refundService;

    private Paiement paiement;
    private Reservation reservation;
    private Evenement evenement;
    private CategorieBillet categorieBillet;
    private LigneReservation ligneReservation;

    @BeforeEach
    void setUp() {
        evenement = Evenement.builder()
                .id(1L)
                .titre("Festival 2026")
                .dateDebut(LocalDateTime.now().plusDays(5)) // >= 48h dans le futur
                .build();

        categorieBillet = CategorieBillet.builder()
                .id(10L)
                .evenement(evenement)
                .quantiteTotale(100)
                .placesVendues(2)
                .build();

        reservation = Reservation.builder()
                .id(20L)
                .statut(StatutReservation.CONFIRMED)
                .montantTotal(new BigDecimal("200.00"))
                .lignes(new ArrayList<>())
                .build();

        ligneReservation = LigneReservation.builder()
                .id(30L)
                .quantite(2)
                .categorieBillet(categorieBillet)
                .reservation(reservation)
                .build();
        reservation.getLignes().add(ligneReservation);

        paiement = Paiement.builder()
                .id(40L)
                .montant(new BigDecimal("200.00"))
                .reservation(reservation)
                .build();
    }

    @Test
    @DisplayName("Doit approuver le remboursement à 100% si demandé >= 48h avant l'événement")
    void testRemboursementValidePlusDe48h() {
        when(paiementRepository.findById(40L)).thenReturn(Optional.of(paiement));
        when(remboursementRepository.save(any(Remboursement.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(billetRepository.findByLigneReservationReservationId(20L)).thenReturn(List.of(
                Billet.builder().id(1L).statut(StatutBillet.VALID).build(),
                Billet.builder().id(2L).statut(StatutBillet.VALID).build()
        ));

        RefundRequest request = RefundRequest.builder().motif("Empêchement personnel").build();
        RefundResponse response = refundService.requestRefund(40L, request);

        assertNotNull(response);
        assertEquals(StatutRemboursement.APPROVED, response.getStatut());
        assertEquals(new BigDecimal("200.00"), response.getMontant());
        assertEquals(0, categorieBillet.getPlacesVendues()); // Les places redeviennent vendables
        assertEquals(StatutReservation.REFUNDED, reservation.getStatut());
    }

    @Test
    @DisplayName("Doit rejeter catégoriquement (0%) le remboursement si demandé moins de 48h avant l'événement")
    void testRemboursementRefuseMoinsDe48h() {
        // Événement dans 24h (< 48h)
        evenement.setDateDebut(LocalDateTime.now().plusHours(24));

        when(paiementRepository.findById(40L)).thenReturn(Optional.of(paiement));

        RefundRequest request = RefundRequest.builder().motif("Annulation tardive").build();

        assertThrows(ValidationException.class, () -> refundService.requestRefund(40L, request));
        verify(remboursementRepository, times(1)).save(argThat(r -> r.getStatut() == StatutRemboursement.REJECTED));
    }
}
