package com.eventpro.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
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
public class CategoryCreateRequest {

    @NotBlank(message = "Le nom de la catégorie est obligatoire")
    private String nom;

    @NotNull(message = "Le prix unitaire est obligatoire")
    @DecimalMin(value = "0.00", inclusive = true, message = "Le prix unitaire ne peut pas être négatif")
    private BigDecimal prixUnitaire;

    @Min(value = 0, message = "La quantité totale ne peut pas être négative")
    @Builder.Default
    private int quantiteTotale = 0;

    @Min(value = 1, message = "Le quota par client doit être d'au moins 1")
    @Builder.Default
    private int quotaMaxParClient = 10;
}
