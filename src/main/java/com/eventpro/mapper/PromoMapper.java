package com.eventpro.mapper;

import com.eventpro.dto.request.PromoCreateRequest;
import com.eventpro.dto.response.PromoResponse;
import com.eventpro.entity.Promotion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PromoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "nombreUtilisations", constant = "0")
    @Mapping(target = "organisateur", ignore = true)
    Promotion toEntity(PromoCreateRequest request);

    @Mapping(target = "valide", expression = "java(entity.estValide())")
    PromoResponse toDto(Promotion entity);
}
