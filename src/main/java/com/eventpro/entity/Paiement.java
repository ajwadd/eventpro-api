package com.eventpro.entity;

import com.eventpro.entity.enums.StatutPaiement;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "paiements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String reference;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Column(name = "date_paiement", nullable = false)
    private LocalDateTime datePaiement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatutPaiement statut = StatutPaiement.PENDING;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    @OneToMany(mappedBy = "paiement", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Remboursement> remboursements = new ArrayList<>();

    public boolean payer() {
        this.statut = StatutPaiement.SUCCESS;
        this.datePaiement = LocalDateTime.now();
        return true;
    }

    public BigDecimal getMontantTotalRembourse() {
        return remboursements.stream()
                .filter(r -> r.getStatut() == com.eventpro.entity.enums.StatutRemboursement.APPROVED)
                .map(Remboursement::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
