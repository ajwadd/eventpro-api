package com.eventpro.service;

import com.eventpro.entity.Promotion;
import com.eventpro.entity.enums.TypeReduction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PromoTest {

    @Test
    @DisplayName("Test calcul réduction pourcentage - 20% sur 500 MAD = 100 MAD")
    void testCalculReductionPourcentage() {
        Promotion promo = Promotion.builder()
                .code("PROMO20")
                .typeReduction(TypeReduction.PERCENTAGE)
                .valeurReduction(new BigDecimal("20"))
                .dateDebut(LocalDateTime.now().minusDays(1))
                .dateFin(LocalDateTime.now().plusDays(5))
                .build();

        BigDecimal remise = promo.calculerReduction(new BigDecimal("500.00"));
        assertEquals(new BigDecimal("100.00"), remise);
    }

    @Test
    @DisplayName("Test calcul réduction montant fixe - 50 MAD sur 100 MAD = 50 MAD")
    void testCalculReductionMontantFixe() {
        Promotion promo = Promotion.builder()
                .code("FIX50")
                .typeReduction(TypeReduction.FIXED_AMOUNT)
                .valeurReduction(new BigDecimal("50.00"))
                .dateDebut(LocalDateTime.now().minusDays(1))
                .dateFin(LocalDateTime.now().plusDays(5))
                .build();

        BigDecimal remise = promo.calculerReduction(new BigDecimal("100.00"));
        assertEquals(new BigDecimal("50.00"), remise);
    }

    @Test
    @DisplayName("Test réduction montant fixe plafonné au sous-total (jamais sous 0 MAD)")
    void testCalculReductionPlafonnee() {
        Promotion promo = Promotion.builder()
                .code("FIX200")
                .typeReduction(TypeReduction.FIXED_AMOUNT)
                .valeurReduction(new BigDecimal("200.00"))
                .dateDebut(LocalDateTime.now().minusDays(1))
                .dateFin(LocalDateTime.now().plusDays(5))
                .build();

        BigDecimal remise = promo.calculerReduction(new BigDecimal("50.00"));
        assertEquals(new BigDecimal("50.00"), remise);
    }
}
