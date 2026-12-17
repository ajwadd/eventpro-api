package com.eventpro.service;

import com.eventpro.dto.request.PaymentRequest;
import com.eventpro.dto.response.PaymentResponse;
import com.eventpro.entity.*;
import com.eventpro.entity.enums.StatutBillet;
import com.eventpro.entity.enums.StatutPaiement;
import com.eventpro.entity.enums.StatutReservation;
import com.eventpro.exception.IdempotencyConflictException;
import com.eventpro.exception.ReservationExpiredException;
import com.eventpro.mapper.PaymentMapper;
import com.eventpro.repository.BilletRepository;
import com.eventpro.repository.PaiementRepository;
import com.eventpro.repository.ReservationRepository;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaiementRepository paiementRepository;
    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private BilletRepository billetRepository;
    @Mock
    private ReservationService reservationService;
    @Mock
    private PaymentMapper paymentMapper;

    @InjectMocks
    private PaymentService paymentService;

    private Reservation reservation;
    private CategorieBillet categorieBillet;
    private LigneReservation ligneReservation;

    @BeforeEach
    void setUp() {
        categorieBillet = CategorieBillet.builder()
                .id(1L)
                .nom("Standard")
                .prixUnitaire(new BigDecimal("150.00"))
                .quantiteTotale(100)
                .placesReservees(2)
                .placesVendues(0)
                .build();

        reservation = Reservation.builder()
                .id(10L)
                .reference("RES-ABC123")
                .dateCreation(LocalDateTime.now())
                .dateExpiration(LocalDateTime.now().plusMinutes(10))
                .statut(StatutReservation.PENDING_PAYMENT)
                .montantTotal(new BigDecimal("300.00"))
                .lignes(new ArrayList<>())
                .build();

        ligneReservation = LigneReservation.builder()
                .id(100L)
                .quantite(2)
                .prixUnitaire(new BigDecimal("150.00"))
                .sousTotal(new BigDecimal("300.00"))
                .categorieBillet(categorieBillet)
                .reservation(reservation)
                .build();

        reservation.getLignes().add(ligneReservation);
    }

    @Test
    @DisplayName("Doit lever IdempotencyConflictException si la même clé est utilisée pour un panier/montant différent")
    void testConflitIdempotence() {
        Reservation autreReservation = Reservation.builder().id(99L).build();
        Paiement existant = Paiement.builder()
                .id(1L)
                .reference("IDEM-KEY-001")
                .montant(new BigDecimal("500.00"))
                .reservation(autreReservation)
                .build();

        when(paiementRepository.findByReference("IDEM-KEY-001")).thenReturn(Optional.of(existant));

        PaymentRequest request = PaymentRequest.builder()
                .idempotencyKey("IDEM-KEY-001")
                .reservationId(10L)
                .montant(new BigDecimal("300.00"))
                .build();

        assertThrows(IdempotencyConflictException.class, () -> paymentService.processPayment(request));
    }

    @Test
    @DisplayName("Doit lever ReservationExpiredException si les 10 minutes sont dépassées")
    void testReservationExpiree() {
        // Expiration dépassée
        reservation.setDateExpiration(LocalDateTime.now().minusMinutes(2));

        when(paiementRepository.findByReference("KEY-123")).thenReturn(Optional.empty());
        when(reservationRepository.findById(10L)).thenReturn(Optional.of(reservation));

        PaymentRequest request = PaymentRequest.builder()
                .idempotencyKey("KEY-123")
                .reservationId(10L)
                .montant(new BigDecimal("300.00"))
                .build();

        assertThrows(ReservationExpiredException.class, () -> paymentService.processPayment(request));
        verify(reservationService, times(1)).expireReservation(10L);
    }

    @Test
    @DisplayName("Doit valider le paiement, convertir les places réservées en vendues et émettre les billets VALID")
    void testPaiementReussiEtEmissionBillets() {
        when(paiementRepository.findByReference("KEY-SUCCESS")).thenReturn(Optional.empty());
        when(reservationRepository.findById(10L)).thenReturn(Optional.of(reservation));
        when(paiementRepository.save(any(Paiement.class))).thenAnswer(i -> i.getArgument(0));

        PaymentResponse mockResponse = PaymentResponse.builder()
                .reference("KEY-SUCCESS")
                .statut(StatutPaiement.SUCCESS)
                .montant(new BigDecimal("300.00"))
                .build();
        when(paymentMapper.toDto(any(Paiement.class))).thenReturn(mockResponse);

        PaymentRequest request = PaymentRequest.builder()
                .idempotencyKey("KEY-SUCCESS")
                .reservationId(10L)
                .montant(new BigDecimal("300.00"))
                .build();

        PaymentResponse response = paymentService.processPayment(request);

        assertNotNull(response);
        assertEquals(StatutPaiement.SUCCESS, response.getStatut());
        assertEquals(StatutReservation.CONFIRMED, reservation.getStatut());
        assertEquals(0, categorieBillet.getPlacesReservees());
        assertEquals(2, categorieBillet.getPlacesVendues());
        verify(billetRepository, times(2)).save(any(Billet.class));
    }
}
