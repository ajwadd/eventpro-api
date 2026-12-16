package com.eventpro.service;

import com.eventpro.dto.request.CategoryCreateRequest;
import com.eventpro.dto.request.EventCreateRequest;
import com.eventpro.dto.response.EventResponse;
import com.eventpro.entity.CategorieBillet;
import com.eventpro.entity.Evenement;
import com.eventpro.entity.Organisateur;
import com.eventpro.exception.ValidationException;
import com.eventpro.mapper.EventMapper;
import com.eventpro.repository.BilletRepository;
import com.eventpro.repository.EvenementRepository;
import com.eventpro.repository.OrganisateurRepository;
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
class EventServiceTest {

    @Mock
    private EvenementRepository evenementRepository;
    @Mock
    private OrganisateurRepository organisateurRepository;
    @Mock
    private BilletRepository billetRepository;
    @Mock
    private EventMapper eventMapper;

    @InjectMocks
    private EventService eventService;

    private Organisateur organisateur;

    @BeforeEach
    void setUp() {
        organisateur = Organisateur.builder().id(1L).nom("Organisateur Test").build();
    }

    @Test
    @DisplayName("Doit lever une exception si la somme des catégories dépasse la capacité de l'événement")
    void testCapaciteDepassee() {
        when(organisateurRepository.findById(1L)).thenReturn(Optional.of(organisateur));

        Evenement evenement = Evenement.builder().capacite(100).build();
        when(eventMapper.toEntity(any(EventCreateRequest.class))).thenReturn(evenement);

        // Capacité totale de l'événement = 100, mais les catégories totalisent 150 (70 + 80)
        EventCreateRequest request = EventCreateRequest.builder()
                .titre("Festival Test")
                .lieu("Casablanca")
                .dateDebut(LocalDateTime.now().plusDays(5))
                .dateFin(LocalDateTime.now().plusDays(6))
                .organisateurId(1L)
                .capacite(100)
                .categories(List.of(
                        CategoryCreateRequest.builder().nom("VIP").prixUnitaire(new BigDecimal("500")).quantiteTotale(70).build(),
                        CategoryCreateRequest.builder().nom("Standard").prixUnitaire(new BigDecimal("200")).quantiteTotale(80).build()
                ))
                .build();

        assertThrows(ValidationException.class, () -> eventService.createEvent(request));
        verify(evenementRepository, never()).save(any());
    }

    @Test
    @DisplayName("Doit diviser équitablement la capacité de l'événement entre les catégories si quantiteTotale n'est pas spécifiée")
    void testDivisionAutomatiqueCapacite() {
        when(organisateurRepository.findById(1L)).thenReturn(Optional.of(organisateur));

        Evenement evenement = Evenement.builder().capacite(1000).build();
        when(eventMapper.toEntity(any(EventCreateRequest.class))).thenReturn(evenement);

        when(eventMapper.toCategoryEntity(any(CategoryCreateRequest.class))).thenAnswer(invocation -> {
            CategoryCreateRequest req = invocation.getArgument(0);
            return CategorieBillet.builder().nom(req.getNom()).quantiteTotale(req.getQuantiteTotale()).build();
        });

        when(evenementRepository.save(any(Evenement.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EventResponse mockResponse = EventResponse.builder()
                .titre("Concert Auto")
                .capacite(1000)
                .placesAllouees(1000)
                .build();
        when(eventMapper.toDto(any(Evenement.class))).thenReturn(mockResponse);

        // 3 catégories avec quantiteTotale = 0 (demande d'auto-division de 1000 places)
        EventCreateRequest request = EventCreateRequest.builder()
                .titre("Concert Auto")
                .lieu("Rabat")
                .dateDebut(LocalDateTime.now().plusDays(10))
                .dateFin(LocalDateTime.now().plusDays(11))
                .organisateurId(1L)
                .capacite(1000)
                .categories(List.of(
                        CategoryCreateRequest.builder().nom("VIP").prixUnitaire(new BigDecimal("600")).quantiteTotale(0).build(),
                        CategoryCreateRequest.builder().nom("Tribune").prixUnitaire(new BigDecimal("300")).quantiteTotale(0).build(),
                        CategoryCreateRequest.builder().nom("Fosse").prixUnitaire(new BigDecimal("150")).quantiteTotale(0).build()
                ))
                .build();

        EventResponse response = eventService.createEvent(request);

        assertNotNull(response);
        assertEquals(3, evenement.getCategories().size());
        // 1000 / 3 = 333, 333, 334
        assertEquals(333, evenement.getCategories().get(0).getQuantiteTotale());
        assertEquals(333, evenement.getCategories().get(1).getQuantiteTotale());
        assertEquals(334, evenement.getCategories().get(2).getQuantiteTotale());
        assertEquals(1000, evenement.getPlacesAllouees());
    }
}
