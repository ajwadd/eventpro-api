package com.eventpro.dto.response;

import com.eventpro.entity.enums.StatutBillet;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketResponse {
    private Long id;
    private String code;
    private StatutBillet statut;
    private String porteurNom;
    private String porteurEmail;
    private String evenementTitre;
    private String categorieNom;
    private LocalDateTime dateEmission;
    private LocalDateTime dateControle;
}
