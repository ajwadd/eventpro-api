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
public class CategoryResponse {
    private Long id;
    private String nom;
    private BigDecimal prixUnitaire;
    private int quantiteTotale;
    private int placesReservees;
    private int placesVendues;
    private int placesDisponibles;
    private int quotaMaxParClient;
}
