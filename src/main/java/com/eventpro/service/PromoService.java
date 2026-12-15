package com.eventpro.service;

import com.eventpro.dto.request.PromoCreateRequest;
import com.eventpro.dto.response.PromoResponse;
import com.eventpro.entity.Organisateur;
import com.eventpro.entity.Promotion;
import com.eventpro.exception.ResourceNotFoundException;
import com.eventpro.exception.ValidationException;
import com.eventpro.mapper.PromoMapper;
import com.eventpro.repository.OrganisateurRepository;
import com.eventpro.repository.PromotionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PromoService {

    private final PromotionRepository promotionRepository;
    private final OrganisateurRepository organisateurRepository;
    private final PromoMapper promoMapper;

    @Transactional
    public PromoResponse createPromo(PromoCreateRequest request) {
        if (request.getDateDebut().isAfter(request.getDateFin())) {
            throw new ValidationException("La date de début doit être antérieure à la date de fin");
        }
        if (promotionRepository.findByCode(request.getCode().toUpperCase().trim()).isPresent()) {
            throw new ValidationException("Un code promotionnel avec ce code existe déjà");
        }

        Organisateur organisateur = organisateurRepository.findById(request.getOrganisateurId())
                .orElseThrow(() -> new ResourceNotFoundException("Organisateur non trouvé avec l'id: " + request.getOrganisateurId()));

        Promotion promotion = promoMapper.toEntity(request);
        promotion.setCode(request.getCode().toUpperCase().trim());
        promotion.setOrganisateur(organisateur);

        Promotion saved = promotionRepository.save(promotion);
        return promoMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public Promotion validateAndGetPromo(String code, BigDecimal sousTotal) {
        if (code == null || code.trim().isEmpty()) {
            return null;
        }
        Optional<Promotion> promoOpt = promotionRepository.findByCode(code.toUpperCase().trim());
        if (promoOpt.isEmpty()) {
            throw new ResourceNotFoundException("Code promo invalide : " + code);
        }
        Promotion promo = promoOpt.get();
        if (!promo.estValide()) {
            throw new ValidationException("Le code promo n'est plus valide ou a expiré");
        }
        return promo;
    }

    @Transactional(readOnly = true)
    public PromoResponse getPromoByCode(String code) {
        Promotion promo = promotionRepository.findByCode(code.toUpperCase().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Code promo introuvable: " + code));
        return promoMapper.toDto(promo);
    }
}
