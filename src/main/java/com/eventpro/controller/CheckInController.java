package com.eventpro.controller;

import com.eventpro.dto.request.CheckInRequest;
import com.eventpro.dto.response.SuccessResponse;
import com.eventpro.dto.response.TicketResponse;
import com.eventpro.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/check-in")
@RequiredArgsConstructor
@Tag(name = "CheckIn", description = "Contrôle d'accès et compostage unique des billets à l'entrée")
public class CheckInController {

    private final TicketService ticketService;

    @PostMapping
    @Operation(summary = "Scanner et composter un billet (renvoie 409 Conflict si déjà composté)")
    public ResponseEntity<SuccessResponse<TicketResponse>> scanTicket(@Valid @RequestBody CheckInRequest request) {
        TicketResponse response = ticketService.scanAndCheckIn(request.getCodeBillet());
        return ResponseEntity.ok(SuccessResponse.of("Billet validé avec succès pour l'entrée.", response));
    }
}
