package com.eventpro.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationItemRequest {

    @NotNull(message = "L'ID de la catégorie est obligatoire")
    private Long categorieId;

    @Min(value = 1, message = "La quantité doit être supérieure à zéro")
    private int quantite;
}
