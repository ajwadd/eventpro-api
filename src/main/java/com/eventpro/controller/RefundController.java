package com.eventpro.controller;

import com.eventpro.dto.request.RefundRequest;
import com.eventpro.dto.response.RefundResponse;
import com.eventpro.dto.response.SuccessResponse;
import com.eventpro.service.RefundService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/refunds")
@RequiredArgsConstructor
@Tag(name = "Refunds", description = "Gestion des demandes de remboursement (règle des 48h)")
public class RefundController {

    private final RefundService refundService;

    @PostMapping("/payments/{paiementId}")
    @Operation(summary = "Demander un remboursement pour un paiement (100% si >= 48h avant l'événement, refus si < 48h)")
    public ResponseEntity<SuccessResponse<RefundResponse>> requestRefund(
            @PathVariable Long paiementId,
            @Valid @RequestBody RefundRequest request) {
        RefundResponse response = refundService.requestRefund(paiementId, request);
        return ResponseEntity.ok(SuccessResponse.of("Demande de remboursement approuvée intégralement.", response));
    }
}
