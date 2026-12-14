package com.eventpro.dto.response;

import com.eventpro.entity.enums.StatutReservation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponse {
    private Long id;
    private String reference;
    private LocalDateTime dateCreation;
    private LocalDateTime dateExpiration;
    private StatutReservation statut;
    private BigDecimal montantTotal;
    private Long clientId;
    private String clientNom;
    private String clientEmail;
    private String codePromo;
    private List<ReservationItemResponse> lignes;
}
