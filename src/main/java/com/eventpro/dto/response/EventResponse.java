package com.eventpro.dto.response;

import com.eventpro.entity.enums.StatutEvenement;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventResponse {
    private Long id;
    private String titre;
    private String description;
    private String lieu;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private LocalDateTime dateOuvertureVente;
    private LocalDateTime dateClotureVente;
    private StatutEvenement statut;
    private int capacite;
    private int placesAllouees;
    private int capaciteRestante;
    private Long organisateurId;
    private String nomOrganisateur;
    private List<CategoryResponse> categories;
}
