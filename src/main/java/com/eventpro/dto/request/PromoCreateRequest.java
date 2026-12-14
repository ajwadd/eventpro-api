package com.eventpro.dto.request;

import com.eventpro.entity.enums.TypeReduction;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class PromoCreateRequest {

    @NotBlank(message = "Le code promo est obligatoire")
    private String code;

    @NotNull(message = "Le type de réduction est obligatoire")
    private TypeReduction typeReduction;

    @NotNull(message = "La valeur de réduction est obligatoire")
    @DecimalMin(value = "0.01", message = "La valeur de réduction doit être positive")
    private BigDecimal valeurReduction;

    @NotNull(message = "La date de début est obligatoire")
    private LocalDateTime dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    @Future(message = "La date de fin doit être future")
    private LocalDateTime dateFin;

    private Integer limiteUtilisation;

    @NotNull(message = "L'ID de l'organisateur est obligatoire")
    private Long organisateurId;
}
