package com.eventpro.security;

import com.eventpro.entity.Client;
import com.eventpro.entity.enums.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String VALID_SECRET = "this-is-a-secure-test-jwt-secret-key-32bytes!";

    @Test
    void generateAndValidateToken_success() {
        JwtService jwtService = new JwtService(VALID_SECRET, 60_000L);
        Client client = Client.builder()
                .id(1L)
                .nom("Karim")
                .email("karim@example.com")
                .motDePasse("hashed")
                .role(Role.CLIENT)
                .build();

        String token = jwtService.generateToken(client);
        assertNotNull(token);
        assertEquals("karim@example.com", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, new UserPrincipal(client)));
    }

    @Test
    void constructor_shortSecret_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new JwtService("too-short", 60_000L));
    }

    @Test
    void isTokenValid_wrongUser_returnsFalse() {
        JwtService jwtService = new JwtService(VALID_SECRET, 60_000L);
        Client client1 = Client.builder()
                .id(1L).nom("User1").email("u1@example.com").motDePasse("h").role(Role.CLIENT).build();
        Client client2 = Client.builder()
                .id(2L).nom("User2").email("u2@example.com").motDePasse("h").role(Role.CLIENT).build();

        String token = jwtService.generateToken(client1);
        assertFalse(jwtService.isTokenValid(token, new UserPrincipal(client2)));
    }
}
