package com.eventpro.mapper;

import com.eventpro.dto.response.TicketResponse;
import com.eventpro.entity.Billet;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TicketMapper {

    @Mapping(target = "porteurNom", source = "ligneReservation.reservation.client.nom")
    @Mapping(target = "porteurEmail", source = "ligneReservation.reservation.client.email")
    @Mapping(target = "evenementTitre", source = "categorieBillet.evenement.titre")
    @Mapping(target = "categorieNom", source = "categorieBillet.nom")
    TicketResponse toDto(Billet entity);
}
