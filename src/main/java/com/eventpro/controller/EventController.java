package com.eventpro.controller;

import com.eventpro.dto.request.EventCreateRequest;
import com.eventpro.dto.response.EventResponse;
import com.eventpro.dto.response.SuccessResponse;
import com.eventpro.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@Tag(name = "Events", description = "Gestion du catalogue et cycle de vie des événements")
public class EventController {

    private final EventService eventService;

    @PostMapping
    @Operation(summary = "Créer un événement avec ses catégories de billets")
    public ResponseEntity<SuccessResponse<EventResponse>> createEvent(@Valid @RequestBody EventCreateRequest request) {
        EventResponse response = eventService.createEvent(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SuccessResponse.of("Événement créé avec succès", response));
    }

    @GetMapping
    @Operation(summary = "Consulter le catalogue des événements publiés")
    public ResponseEntity<SuccessResponse<List<EventResponse>>> getPublishedEvents() {
        List<EventResponse> response = eventService.getPublishedEvents();
        return ResponseEntity.ok(SuccessResponse.of("Liste des événements publiés", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir les détails d'un événement")
    public ResponseEntity<SuccessResponse<EventResponse>> getEventById(@PathVariable Long id) {
        EventResponse response = eventService.getEventById(id);
        return ResponseEntity.ok(SuccessResponse.of("Détails de l'événement", response));
    }

    @PutMapping("/{id}/publish")
    @Operation(summary = "Publier un événement")
    public ResponseEntity<SuccessResponse<EventResponse>> publishEvent(@PathVariable Long id) {
        EventResponse response = eventService.publishEvent(id);
        return ResponseEntity.ok(SuccessResponse.of("Événement publié avec succès", response));
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "Annuler un événement (déclenche le remboursement automatique)")
    public ResponseEntity<SuccessResponse<EventResponse>> cancelEvent(@PathVariable Long id) {
        EventResponse response = eventService.cancelEvent(id);
        return ResponseEntity.ok(SuccessResponse.of("Événement annulé et places libérées", response));
    }

    @GetMapping("/{id}/sales")
    @Operation(summary = "Consulter les statistiques de ventes de l'événement")
    public ResponseEntity<SuccessResponse<Map<String, Object>>> getEventSales(@PathVariable Long id) {
        Map<String, Object> stats = eventService.getEventSalesStatistics(id);
        return ResponseEntity.ok(SuccessResponse.of("Statistiques de vente", stats));
    }
}
