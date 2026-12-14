package com.eventpro.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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
public class EventCreateRequest {

    @NotBlank(message = "Le titre de l'événement est obligatoire")
    private String titre;

    private String description;

    @NotBlank(message = "Le lieu est obligatoire")
    private String lieu;

    @NotNull(message = "La date de début est obligatoire")
    @Future(message = "La date de début doit être dans le futur")
    private LocalDateTime dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    @Future(message = "La date de fin doit être dans le futur")
    private LocalDateTime dateFin;

    private LocalDateTime dateOuvertureVente;
    private LocalDateTime dateClotureVente;

    @NotNull(message = "La capacité globale de l'événement est obligatoire")
    @jakarta.validation.constraints.Min(value = 1, message = "La capacité globale de l'événement doit être d'au moins 1")
    private Integer capacite;

    @NotNull(message = "L'ID de l'organisateur est obligatoire")
    private Long organisateurId;

    @NotEmpty(message = "L'événement doit contenir au moins une catégorie de billet")
    @Valid
    private List<CategoryCreateRequest> categories;
}
