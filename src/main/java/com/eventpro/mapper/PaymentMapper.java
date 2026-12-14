package com.eventpro.mapper;

import com.eventpro.dto.response.PaymentResponse;
import com.eventpro.entity.Paiement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    @Mapping(target = "reservationId", source = "reservation.id")
    @Mapping(target = "reservationReference", source = "reservation.reference")
    PaymentResponse toDto(Paiement entity);
}
