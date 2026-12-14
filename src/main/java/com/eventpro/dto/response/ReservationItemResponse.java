package com.eventpro.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationItemResponse {
    private Long id;
    private Long categorieId;
    private String categorieNom;
    private int quantite;
    private BigDecimal prixUnitaire;
    private BigDecimal sousTotal;
}
