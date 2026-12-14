package com.eventpro.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {

    @NotBlank(message = "La clé d'idempotence ou référence de paiement est obligatoire")
    private String idempotencyKey;

    @NotNull(message = "L'ID de réservation est obligatoire")
    private Long reservationId;

    @NotNull(message = "Le montant est obligatoire")
    @DecimalMin(value = "0.00", inclusive = true, message = "Le montant ne peut pas être négatif")
    private BigDecimal montant;
}
