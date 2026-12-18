package com.eventpro.service;

import com.eventpro.dto.request.RegisterRequest;
import com.eventpro.dto.response.AuthResponse;
import com.eventpro.entity.Client;
import com.eventpro.entity.enums.Role;
import com.eventpro.exception.ValidationException;
import com.eventpro.repository.ClientRepository;
import com.eventpro.repository.OrganisateurRepository;
import com.eventpro.repository.UtilisateurRepository;
import com.eventpro.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UtilisateurRepository utilisateurRepository;
    @Mock
    private ClientRepository clientRepository;
    @Mock
    private OrganisateurRepository organisateurRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_client_success() {
        RegisterRequest req = RegisterRequest.builder()
                .nom("Sara")
                .email("Sara@Example.com")
                .motDePasse("StrongPass123!")
                .telephone("+212600000000")
                .build();

        when(utilisateurRepository.existsByEmail("sara@example.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass123!")).thenReturn("bcrypt-hash");
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> {
            Client c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });
        when(jwtService.generateToken(any())).thenReturn("jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(86400000L);

        AuthResponse res = authService.register(req);

        assertEquals("jwt-token", res.getToken());
        assertEquals("Bearer", res.getTokenType());
        assertEquals(Role.CLIENT, res.getRole());
        assertEquals("sara@example.com", res.getEmail());
        verify(clientRepository).save(any(Client.class));
    }

    @Test
    void register_adminRole_throwsValidationException() {
        RegisterRequest req = RegisterRequest.builder()
                .nom("Hacker")
                .email("hacker@example.com")
                .motDePasse("StrongPass123!")
                .role(Role.ADMIN)
                .build();

        when(utilisateurRepository.existsByEmail("hacker@example.com")).thenReturn(false);

        assertThrows(ValidationException.class, () -> authService.register(req));
        verifyNoInteractions(clientRepository, organisateurRepository);
    }

    @Test
    void register_duplicateEmail_throwsValidationException() {
        RegisterRequest req = RegisterRequest.builder()
                .nom("Dup")
                .email("dup@example.com")
                .motDePasse("StrongPass123!")
                .build();

        when(utilisateurRepository.existsByEmail("dup@example.com")).thenReturn(true);

        assertThrows(ValidationException.class, () -> authService.register(req));
    }
}
