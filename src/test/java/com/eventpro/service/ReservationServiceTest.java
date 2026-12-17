package com.eventpro.service;

import com.eventpro.dto.request.ReservationItemRequest;
import com.eventpro.dto.request.ReservationRequest;
import com.eventpro.dto.response.ReservationResponse;
import com.eventpro.entity.CategorieBillet;
import com.eventpro.entity.Client;
import com.eventpro.entity.Evenement;
import com.eventpro.entity.Reservation;
import com.eventpro.entity.enums.StatutEvenement;
import com.eventpro.entity.enums.StatutReservation;
import com.eventpro.exception.InsufficientStockException;
import com.eventpro.mapper.ReservationMapper;
import com.eventpro.repository.CategorieBilletRepository;
import com.eventpro.repository.ClientRepository;
import com.eventpro.repository.EvenementRepository;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private CategorieBilletRepository categorieBilletRepository;
    @Mock
    private ClientRepository clientRepository;
    @Mock
    private EvenementRepository evenementRepository;
    @Mock
    private PromoService promoService;
    @Mock
    private ReservationMapper reservationMapper;

    @InjectMocks
    private ReservationService reservationService;

    private Client client;
    private Evenement evenement;
    private CategorieBillet categorieBillet;

    @BeforeEach
    void setUp() {
        client = Client.builder().id(1L).nom("Yassine").email("yassine@example.com").build();
        evenement = Evenement.builder().id(10L).titre("Concert Test").statut(StatutEvenement.PUBLISHED)
                .dateDebut(LocalDateTime.now().plusDays(10)).dateFin(LocalDateTime.now().plusDays(11)).build();
        categorieBillet = CategorieBillet.builder()
                .id(100L)
                .nom("VIP")
                .prixUnitaire(new BigDecimal("100.00"))
                .quantiteTotale(5)
                .placesReservees(4) // Reste seulement 1 place disponible !
                .placesVendues(0)
                .quotaMaxParClient(5)
                .evenement(evenement)
                .build();
    }

    @Test
    @DisplayName("Doit lever InsufficientStockException si la quantité demandée dépasse le stock disponible")
    void testReservationStockInsuffisant() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(evenementRepository.findById(10L)).thenReturn(Optional.of(evenement));
        when(categorieBilletRepository.findByIdWithLock(100L)).thenReturn(Optional.of(categorieBillet));

        // Demande 2 places alors qu'il n'en reste que 1
        ReservationRequest request = ReservationRequest.builder()
                .clientId(1L)
                .evenementId(10L)
                .lignes(List.of(ReservationItemRequest.builder().categorieId(100L).quantite(2).build()))
                .build();

        assertThrows(InsufficientStockException.class, () -> reservationService.createReservation(request));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Doit réserver avec succès et bloquer les places temporairement sous PESSIMISTIC_WRITE")
    void testReservationSucces() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(evenementRepository.findById(10L)).thenReturn(Optional.of(evenement));
        when(categorieBilletRepository.findByIdWithLock(100L)).thenReturn(Optional.of(categorieBillet));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReservationResponse mockResponse = ReservationResponse.builder()
                .reference("RES-12345")
                .statut(StatutReservation.PENDING_PAYMENT)
                .montantTotal(new BigDecimal("100.00"))
                .build();
        when(reservationMapper.toDto(any(Reservation.class))).thenReturn(mockResponse);

        ReservationRequest request = ReservationRequest.builder()
                .clientId(1L)
                .evenementId(10L)
                .lignes(List.of(ReservationItemRequest.builder().categorieId(100L).quantite(1).build()))
                .build();

        ReservationResponse response = reservationService.createReservation(request);

        assertNotNull(response);
        assertEquals(StatutReservation.PENDING_PAYMENT, response.getStatut());
        assertEquals(5, categorieBillet.getPlacesReservees()); // 4 + 1
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }
}
