package com.eventpro.dto.response;

import com.eventpro.entity.enums.StatutRemboursement;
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
public class RefundResponse {
    private Long id;
    private Long paiementId;
    private BigDecimal montant;
    private String motif;
    private LocalDateTime dateDemande;
    private StatutRemboursement statut;
}
