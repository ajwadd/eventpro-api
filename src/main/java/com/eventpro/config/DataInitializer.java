package com.eventpro.config;

import com.eventpro.entity.*;
import com.eventpro.entity.enums.Role;
import com.eventpro.entity.enums.StatutEvenement;
import com.eventpro.entity.enums.TypeReduction;
import com.eventpro.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Configuration
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(
            OrganisateurRepository organisateurRepository,
            ClientRepository clientRepository,
            AgentControleRepository agentControleRepository,
            AdministrateurRepository administrateurRepository,
            EvenementRepository evenementRepository,
            PromotionRepository promotionRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            if (organisateurRepository.count() == 0) {
                log.info("Initialisation du jeu de données de test (profil dev)...");

                String devPasswordHash = passwordEncoder.encode("DevPass123!");

                Organisateur organisateur = Organisateur.builder()
                        .nom("Festival Prod Maroc")
                        .email("contact@festivalprod.ma")
                        .motDePasse(devPasswordHash)
                        .role(Role.ORGANISATEUR)
                        .nomOrganisation("Festival Prod")
                        .build();
                organisateur = organisateurRepository.save(organisateur);

                Client client = Client.builder()
                        .nom("Karim Alami")
                        .email("karim.alami@example.com")
                        .motDePasse(devPasswordHash)
                        .role(Role.CLIENT)
                        .telephone("+212600112233")
                        .build();
                clientRepository.save(client);

                AgentControle agent = AgentControle.builder()
                        .nom("Agent Entrée")
                        .email("agent@eventpro.ma")
                        .motDePasse(devPasswordHash)
                        .role(Role.AGENT)
                        .build();
                agentControleRepository.save(agent);

                Administrateur admin = Administrateur.builder()
                        .nom("Admin EventPro")
                        .email("admin@eventpro.ma")
                        .motDePasse(devPasswordHash)
                        .role(Role.ADMIN)
                        .build();
                administrateurRepository.save(admin);

                Evenement evenement = Evenement.builder()
                        .titre("Festival Mawazine 2026")
                        .description("Le plus grand festival de musique du Maroc avec des artistes internationaux.")
                        .lieu("Rabat, OLM Souissi")
                        .dateDebut(LocalDateTime.now().plusDays(15))
                        .dateFin(LocalDateTime.now().plusDays(16))
                        .dateOuvertureVente(LocalDateTime.now().minusDays(1))
                        .dateClotureVente(LocalDateTime.now().plusDays(14))
                        .capacite(350)
                        .statut(StatutEvenement.PUBLISHED)
                        .organisateur(organisateur)
                        .build();

                CategorieBillet vip = CategorieBillet.builder()
                        .nom("VIP Lounge")
                        .prixUnitaire(new BigDecimal("800.00"))
                        .quantiteTotale(50)
                        .placesReservees(0)
                        .placesVendues(0)
                        .quotaMaxParClient(5)
                        .evenement(evenement)
                        .build();

                CategorieBillet standard = CategorieBillet.builder()
                        .nom("Pass Standard")
                        .prixUnitaire(new BigDecimal("300.00"))
                        .quantiteTotale(300)
                        .placesReservees(0)
                        .placesVendues(0)
                        .quotaMaxParClient(10)
                        .evenement(evenement)
                        .build();

                evenement.addCategorie(vip);
                evenement.addCategorie(standard);
                evenementRepository.save(evenement);

                Promotion promo = Promotion.builder()
                        .code("SUMMER20")
                        .typeReduction(TypeReduction.PERCENTAGE)
                        .valeurReduction(new BigDecimal("20.00"))
                        .dateDebut(LocalDateTime.now().minusDays(1))
                        .dateFin(LocalDateTime.now().plusMonths(1))
                        .limiteUtilisation(100)
                        .nombreUtilisations(0)
                        .organisateur(organisateur)
                        .build();
                promotionRepository.save(promo);

                log.info("Données de test initialisées avec succès ! (Événement ID: {}, Client ID: {}, Promo: SUMMER20)",
                        evenement.getId(), client.getId());
            }
        };
    }
}
