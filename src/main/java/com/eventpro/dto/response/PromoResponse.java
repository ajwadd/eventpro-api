package com.eventpro.dto.response;

import com.eventpro.entity.enums.TypeReduction;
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
public class PromoResponse {
    private Long id;
    private String code;
    private TypeReduction typeReduction;
    private BigDecimal valeurReduction;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private Integer limiteUtilisation;
    private int nombreUtilisations;
    private boolean valide;
}
