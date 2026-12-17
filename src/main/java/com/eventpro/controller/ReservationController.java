package com.eventpro.controller;

import com.eventpro.dto.request.ReservationRequest;
import com.eventpro.dto.response.ReservationResponse;
import com.eventpro.dto.response.SuccessResponse;
import com.eventpro.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservations", description = "Gestion des réservations temporaires (10 minutes) et verrous de stock")
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    @Operation(summary = "Créer une réservation temporaire (bloque les places pendant 10 minutes sous verrou PESSIMISTIC_WRITE)")
    public ResponseEntity<SuccessResponse<ReservationResponse>> createReservation(@Valid @RequestBody ReservationRequest request) {
        ReservationResponse response = reservationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SuccessResponse.of("Réservation créée. Vous avez 10 minutes pour procéder au paiement.", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une réservation par son ID")
    public ResponseEntity<SuccessResponse<ReservationResponse>> getReservationById(@PathVariable Long id) {
        ReservationResponse response = reservationService.getReservationById(id);
        return ResponseEntity.ok(SuccessResponse.of("Détails de la réservation", response));
    }

    @GetMapping("/ref/{reference}")
    @Operation(summary = "Consulter une réservation par sa référence")
    public ResponseEntity<SuccessResponse<ReservationResponse>> getReservationByReference(@PathVariable String reference) {
        ReservationResponse response = reservationService.getReservationByReference(reference);
        return ResponseEntity.ok(SuccessResponse.of("Détails de la réservation", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Annuler une réservation en attente de paiement")
    public ResponseEntity<SuccessResponse<Void>> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.ok(SuccessResponse.of("Réservation annulée et places libérées", null));
    }
}
