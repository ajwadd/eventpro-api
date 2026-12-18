package com.eventpro.service;

import com.eventpro.dto.request.LoginRequest;
import com.eventpro.dto.request.RegisterRequest;
import com.eventpro.dto.response.AuthResponse;
import com.eventpro.entity.Client;
import com.eventpro.entity.Organisateur;
import com.eventpro.entity.Utilisateur;
import com.eventpro.entity.enums.Role;
import com.eventpro.exception.ValidationException;
import com.eventpro.repository.ClientRepository;
import com.eventpro.repository.OrganisateurRepository;
import com.eventpro.repository.UtilisateurRepository;
import com.eventpro.security.JwtService;
import com.eventpro.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final ClientRepository clientRepository;
    private final OrganisateurRepository organisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (utilisateurRepository.existsByEmail(normalizedEmail)) {
            throw new ValidationException("Un compte existe déjà avec cet email.");
        }

        Role requestedRole = request.getRole() != null ? request.getRole() : Role.CLIENT;
        if (requestedRole == Role.ADMIN || requestedRole == Role.AGENT) {
            throw new ValidationException("L'inscription publique n'est autorisée que pour les rôles CLIENT ou ORGANISATEUR.");
        }

        String encodedPassword = passwordEncoder.encode(request.getMotDePasse());
        Utilisateur savedUser;

        if (requestedRole == Role.ORGANISATEUR) {
            Organisateur organisateur = Organisateur.builder()
                    .nom(request.getNom().trim())
                    .email(normalizedEmail)
                    .motDePasse(encodedPassword)
                    .role(Role.ORGANISATEUR)
                    .nomOrganisation(request.getNomOrganisation() != null ? request.getNomOrganisation().trim() : request.getNom().trim())
                    .build();
            savedUser = organisateurRepository.save(organisateur);
        } else {
            Client client = Client.builder()
                    .nom(request.getNom().trim())
                    .email(normalizedEmail)
                    .motDePasse(encodedPassword)
                    .role(Role.CLIENT)
                    .telephone(request.getTelephone())
                    .build();
            savedUser = clientRepository.save(client);
        }

        String token = jwtService.generateToken(savedUser);
        return buildAuthResponse(savedUser, token);
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getMotDePasse())
        );

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        Utilisateur utilisateur = utilisateurRepository.findById(principal.getId())
                .orElseThrow(() -> new ValidationException("Utilisateur introuvable."));

        String token = jwtService.generateToken(utilisateur);
        return buildAuthResponse(utilisateur, token);
    }

    private AuthResponse buildAuthResponse(Utilisateur user, String token) {
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationMs())
                .userId(user.getId())
                .nom(user.getNom())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}
