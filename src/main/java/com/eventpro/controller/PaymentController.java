package com.eventpro.controller;

import com.eventpro.dto.request.PaymentRequest;
import com.eventpro.dto.response.PaymentResponse;
import com.eventpro.dto.response.SuccessResponse;
import com.eventpro.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Simulation de paiement sécurisée et idempotente")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @Operation(summary = "Valider le paiement d'une réservation (vérification stricte du délai de 10 min et génération des billets)")
    public ResponseEntity<SuccessResponse<PaymentResponse>> processPayment(@Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.processPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SuccessResponse.of("Paiement validé avec succès. Les billets électroniques sont générés.", response));
    }

    @GetMapping("/ref/{reference}")
    @Operation(summary = "Consulter les détails d'un paiement par référence")
    public ResponseEntity<SuccessResponse<PaymentResponse>> getPaymentByReference(@PathVariable String reference) {
        PaymentResponse response = paymentService.getPaymentByReference(reference);
        return ResponseEntity.ok(SuccessResponse.of("Détails du paiement", response));
    }
}
