package com.eventpro.mapper;

import com.eventpro.dto.request.CategoryCreateRequest;
import com.eventpro.dto.request.EventCreateRequest;
import com.eventpro.dto.response.CategoryResponse;
import com.eventpro.dto.response.EventResponse;
import com.eventpro.entity.CategorieBillet;
import com.eventpro.entity.Evenement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EventMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "statut", ignore = true)
    @Mapping(target = "organisateur", ignore = true)
    @Mapping(target = "categories", ignore = true)
    Evenement toEntity(EventCreateRequest request);

    @Mapping(target = "organisateurId", source = "organisateur.id")
    @Mapping(target = "nomOrganisateur", source = "organisateur.nom")
    @Mapping(target = "placesAllouees", expression = "java(entity.getPlacesAllouees())")
    @Mapping(target = "capaciteRestante", expression = "java(entity.getCapaciteRestante())")
    EventResponse toDto(Evenement entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "placesReservees", constant = "0")
    @Mapping(target = "placesVendues", constant = "0")
    @Mapping(target = "evenement", ignore = true)
    @Mapping(target = "billets", ignore = true)
    CategorieBillet toCategoryEntity(CategoryCreateRequest request);

    @Mapping(target = "placesDisponibles", expression = "java(entity.getPlacesDisponibles())")
    CategoryResponse toCategoryDto(CategorieBillet entity);
}
