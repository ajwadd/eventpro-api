package com.eventpro.controller;

import com.eventpro.dto.request.LoginRequest;
import com.eventpro.dto.request.RegisterRequest;
import com.eventpro.dto.response.AuthResponse;
import com.eventpro.dto.response.SuccessResponse;
import com.eventpro.security.UserPrincipal;
import com.eventpro.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Inscription, connexion et gestion des tokens JWT")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Créer un compte CLIENT ou ORGANISATEUR et obtenir un token JWT")
    public ResponseEntity<SuccessResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SuccessResponse.of("Compte créé avec succès", response));
    }

    @PostMapping("/login")
    @Operation(summary = "Se connecter et obtenir un token JWT")
    public ResponseEntity<SuccessResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(SuccessResponse.of("Connexion réussie", response));
    }

    @GetMapping("/me")
    @Operation(summary = "Obtenir le profil de l'utilisateur authentifié")
    public ResponseEntity<SuccessResponse<Map<String, Object>>> me(@AuthenticationPrincipal UserPrincipal principal) {
        Map<String, Object> profile = Map.of(
                "userId", principal.getId(),
                "nom", principal.getNom(),
                "email", principal.getEmail(),
                "role", principal.getRole()
        );
        return ResponseEntity.ok(SuccessResponse.of("Profil utilisateur", profile));
    }
}
