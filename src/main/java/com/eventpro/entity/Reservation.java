package com.eventpro.entity;

import com.eventpro.entity.enums.StatutReservation;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "reservations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String reference;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_expiration", nullable = false)
    private LocalDateTime dateExpiration;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatutReservation statut = StatutReservation.PENDING_PAYMENT;

    @Column(name = "montant_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantTotal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "promotion_id")
    private Promotion promotion;

    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LigneReservation> lignes = new ArrayList<>();

    @OneToOne(mappedBy = "reservation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Paiement paiement;

    public BigDecimal calculerTotal() {
        BigDecimal sousTotal = lignes.stream()
                .map(LigneReservation::calculerSousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (promotion != null && promotion.estValide()) {
            BigDecimal remise = promotion.calculerReduction(sousTotal);
            this.montantTotal = sousTotal.subtract(remise).max(BigDecimal.ZERO);
        } else {
            this.montantTotal = sousTotal;
        }
        return this.montantTotal;
    }

    public void confirmer() {
        this.statut = StatutReservation.CONFIRMED;
    }

    public void annuler() {
        this.statut = StatutReservation.CANCELLED;
    }

    public void expirer() {
        this.statut = StatutReservation.EXPIRED;
    }

    public void addLigne(LigneReservation ligne) {
        lignes.add(ligne);
        ligne.setReservation(this);
    }
}
