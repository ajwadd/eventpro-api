package com.eventpro.repository;

import com.eventpro.entity.Evenement;
import com.eventpro.entity.enums.StatutEvenement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EvenementRepository extends JpaRepository<Evenement, Long> {
    List<Evenement> findByStatut(StatutEvenement statut);
    List<Evenement> findByOrganisateurId(Long organisateurId);
    Optional<Evenement> findByIdAndStatut(Long id, StatutEvenement statut);
}
