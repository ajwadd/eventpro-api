package com.eventpro.mapper;

import com.eventpro.dto.response.ReservationItemResponse;
import com.eventpro.dto.response.ReservationResponse;
import com.eventpro.entity.LigneReservation;
import com.eventpro.entity.Reservation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReservationMapper {

    @Mapping(target = "clientId", source = "client.id")
    @Mapping(target = "clientNom", source = "client.nom")
    @Mapping(target = "clientEmail", source = "client.email")
    @Mapping(target = "codePromo", source = "promotion.code")
    @Mapping(target = "lignes", source = "lignes")
    ReservationResponse toDto(Reservation entity);

    @Mapping(target = "categorieId", source = "categorieBillet.id")
    @Mapping(target = "categorieNom", source = "categorieBillet.nom")
    ReservationItemResponse toItemDto(LigneReservation entity);
}
