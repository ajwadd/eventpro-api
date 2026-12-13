package com.eventpro.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "organisateurs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Organisateur extends Utilisateur {

    @Column(name = "nom_organisation")
    private String nomOrganisation;

    @OneToMany(mappedBy = "organisateur", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Evenement> evenements = new ArrayList<>();

    @OneToMany(mappedBy = "organisateur", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Promotion> promotions = new ArrayList<>();

    public Evenement creerEvenement(Evenement evenement) {
        evenement.setOrganisateur(this);
        this.evenements.add(evenement);
        return evenement;
    }

    public void modifierEvenement(Evenement evenement) {
        // Logique métier de mise à jour
    }
}
