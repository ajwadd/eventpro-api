package com.eventpro.entity;

import com.eventpro.entity.enums.StatutBillet;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "billets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Billet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(name = "date_emission", nullable = false)
    private LocalDateTime dateEmission;

    @Column(name = "date_controle")
    private LocalDateTime dateControle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatutBillet statut = StatutBillet.VALID;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ligne_reservation_id", nullable = false)
    private LigneReservation ligneReservation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categorie_billet_id", nullable = false)
    private CategorieBillet categorieBillet;

    public boolean valider() {
        return this.statut == StatutBillet.VALID;
    }

    public boolean controler() {
        if (this.statut == StatutBillet.VALID) {
            this.statut = StatutBillet.USED;
            this.dateControle = LocalDateTime.now();
            return true;
        }
        return false;
    }
}
