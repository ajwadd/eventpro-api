package com.eventpro.controller;

import com.eventpro.dto.response.SuccessResponse;
import com.eventpro.dto.response.TicketResponse;
import com.eventpro.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Tag(name = "Tickets", description = "Consultation des billets électroniques")
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/code/{code}")
    @Operation(summary = "Consulter un billet par son code unique")
    public ResponseEntity<SuccessResponse<TicketResponse>> getTicketByCode(@PathVariable String code) {
        TicketResponse response = ticketService.getTicketByCode(code);
        return ResponseEntity.ok(SuccessResponse.of("Détails du billet", response));
    }

    @GetMapping("/reservation/{reservationId}")
    @Operation(summary = "Lister tous les billets émis pour une réservation")
    public ResponseEntity<SuccessResponse<List<TicketResponse>>> getTicketsByReservation(@PathVariable Long reservationId) {
        List<TicketResponse> response = ticketService.getTicketsByReservation(reservationId);
        return ResponseEntity.ok(SuccessResponse.of("Billets de la réservation", response));
    }
}
