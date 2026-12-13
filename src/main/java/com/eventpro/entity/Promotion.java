package com.eventpro.entity;

import com.eventpro.entity.enums.TypeReduction;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@Table(name = "promotions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_reduction", nullable = false)
    private TypeReduction typeReduction;

    @Column(name = "valeur_reduction", nullable = false, precision = 12, scale = 2)
    private BigDecimal valeurReduction;

    @Column(name = "date_debut", nullable = false)
    private LocalDateTime dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDateTime dateFin;

    @Column(name = "limite_utilisation")
    private Integer limiteUtilisation;

    @Column(name = "nombre_utilisations", nullable = false)
    @Builder.Default
    private int nombreUtilisations = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organisateur_id", nullable = false)
    private Organisateur organisateur;

    public boolean estValide() {
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(dateDebut) || now.isAfter(dateFin)) {
            return false;
        }
        if (limiteUtilisation != null && nombreUtilisations >= limiteUtilisation) {
            return false;
        }
        return true;
    }

    public BigDecimal calculerReduction(BigDecimal sousTotal) {
        if (sousTotal == null || sousTotal.compareTo(BigDecimal.ZERO) <= 0 || !estValide()) {
            return BigDecimal.ZERO;
        }
        BigDecimal remise;
        if (typeReduction == TypeReduction.PERCENTAGE) {
            remise = sousTotal.multiply(valeurReduction)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        } else {
            // FIXED_AMOUNT
            remise = valeurReduction;
        }
        // La remise ne peut pas dépasser le sous-total
        return remise.min(sousTotal);
    }

    public void incrementerUtilisation() {
        this.nombreUtilisations++;
    }
}
