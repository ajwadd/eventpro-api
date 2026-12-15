package com.eventpro.service;

import com.eventpro.dto.response.TicketResponse;
import com.eventpro.entity.Billet;
import com.eventpro.entity.enums.StatutBillet;
import com.eventpro.exception.ResourceNotFoundException;
import com.eventpro.exception.TicketAlreadyUsedException;
import com.eventpro.exception.ValidationException;
import com.eventpro.mapper.TicketMapper;
import com.eventpro.repository.BilletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final BilletRepository billetRepository;
    private final TicketMapper ticketMapper;

    @Transactional
    public TicketResponse scanAndCheckIn(String codeBillet) {
        if (codeBillet == null || codeBillet.trim().isEmpty()) {
            throw new ValidationException("Le code de billet est obligatoire.");
        }

        Billet billet = billetRepository.findByCode(codeBillet.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Billet introuvable pour le code: " + codeBillet));

        // Règle 7 : Contrôle d'accès & Règle 13 : Erreur 409 Conflict si déjà utilisé
        if (billet.getStatut() == StatutBillet.USED) {
            throw new TicketAlreadyUsedException("Le billet présenté a déjà été scanné à l'entrée (statut USED).");
        }

        if (billet.getStatut() == StatutBillet.CANCELLED) {
            throw new ValidationException("Le billet est invalide ou annulé.");
        }

        boolean success = billet.controler();
        if (!success) {
            throw new ValidationException("Impossible de composter ce billet.");
        }

        return ticketMapper.toDto(billet);
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicketByCode(String codeBillet) {
        Billet billet = billetRepository.findByCode(codeBillet.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Billet introuvable pour le code: " + codeBillet));
        return ticketMapper.toDto(billet);
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> getTicketsByReservation(Long reservationId) {
        return billetRepository.findByLigneReservationReservationId(reservationId).stream()
                .map(ticketMapper::toDto)
                .collect(Collectors.toList());
    }
}
