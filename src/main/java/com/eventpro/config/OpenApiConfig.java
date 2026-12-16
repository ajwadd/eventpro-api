package com.eventpro.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String BEARER_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI eventProOpenAPI() {
        return new OpenAPI()
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(BEARER_SCHEME_NAME, new SecurityScheme()
                                .name(BEARER_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .info(new Info()
                        .title("EventPro Billetterie API")
                        .description("API REST pour la gestion et la vente de billets d'événements avec gestion des verrous pessimistes (PESSIMISTIC_WRITE), réservations temporaires (10 min), paiements idempotents, compostage unique et authentification JWT.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("EventPro Support Team")
                                .email("support@eventpro.com"))
                        .license(new License().name("Apache 2.0").url("https://springdoc.org")));
    }
}
