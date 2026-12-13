package com.eventpro.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categories_billet")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategorieBillet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(name = "prix_unitaire", nullable = false, precision = 12, scale = 2)
    private BigDecimal prixUnitaire;

    @Column(name = "quantite_totale", nullable = false)
    private int quantiteTotale;

    @Column(name = "places_reservees", nullable = false)
    @Builder.Default
    private int placesReservees = 0;

    @Column(name = "places_vendues", nullable = false)
    @Builder.Default
    private int placesVendues = 0;

    @Column(name = "quota_max_par_client", nullable = false)
    @Builder.Default
    private int quotaMaxParClient = 10;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evenement_id", nullable = false)
    private Evenement evenement;

    @OneToMany(mappedBy = "categorieBillet", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Billet> billets = new ArrayList<>();

    public int getPlacesDisponibles() {
        return quantiteTotale - (placesReservees + placesVendues);
    }

    public boolean verifierStock(int quantite) {
        return quantite > 0 && quantite <= getPlacesDisponibles();
    }

    public void reserver(int quantite) {
        this.placesReservees += quantite;
    }

    public void libererReservation(int quantite) {
        this.placesReservees = Math.max(0, this.placesReservees - quantite);
    }

    public void validerVente(int quantite) {
        this.placesReservees = Math.max(0, this.placesReservees - quantite);
        this.placesVendues += quantite;
    }

    public void annulerVente(int quantite) {
        this.placesVendues = Math.max(0, this.placesVendues - quantite);
    }
}
