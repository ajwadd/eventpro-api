package com.eventpro.controller;

import com.eventpro.dto.request.PromoCreateRequest;
import com.eventpro.dto.response.PromoResponse;
import com.eventpro.dto.response.SuccessResponse;
import com.eventpro.service.PromoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/promotions")
@RequiredArgsConstructor
@Tag(name = "Promotions", description = "Gestion des codes promotionnels")
public class PromoController {

    private final PromoService promoService;

    @PostMapping
    @Operation(summary = "Créer un code promo (pourcentage ou montant fixe en MAD)")
    public ResponseEntity<SuccessResponse<PromoResponse>> createPromo(@Valid @RequestBody PromoCreateRequest request) {
        PromoResponse response = promoService.createPromo(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SuccessResponse.of("Code promotionnel créé avec succès", response));
    }

    @GetMapping("/{code}")
    @Operation(summary = "Vérifier la validité d'un code promo")
    public ResponseEntity<SuccessResponse<PromoResponse>> getPromo(@PathVariable String code) {
        PromoResponse response = promoService.getPromoByCode(code);
        return ResponseEntity.ok(SuccessResponse.of("Détails du code promotionnel", response));
    }
}
