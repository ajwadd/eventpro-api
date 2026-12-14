package com.eventpro.dto.response;

import com.eventpro.entity.enums.StatutPaiement;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    private Long id;
    private String reference;
    private Long reservationId;
    private String reservationReference;
    private BigDecimal montant;
    private LocalDateTime datePaiement;
    private StatutPaiement statut;
}
