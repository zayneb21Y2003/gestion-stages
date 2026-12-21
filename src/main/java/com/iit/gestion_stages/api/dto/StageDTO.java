package com.iit.gestion_stages.api.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.iit.gestion_stages.model.Stage;
import com.iit.gestion_stages.model.enums.StatutSoutenance;
import com.iit.gestion_stages.model.enums.StatutStage;

/**
 * Stage envoyé en JSON. On ne renvoie jamais l'entité Stage directement :
 * relations LAZY, boucles infinies (stage -> reunions -> stage...) et
 * données sensibles (mot de passe de l'étudiant / de l'enseignant).
 */
public record StageDTO(
        Long id,
        String sujet,
        String description,
        LocalDate dateDebut,
        LocalDate dateFin,
        StatutStage statut,
        PersonneDTO etudiant,
        EntrepriseDTO entreprise,
        PersonneDTO encadrant,
        boolean encadrementAccepte,
        LocalDateTime dateSoutenance,
        StatutSoutenance statutSoutenance) {

    /** L'encadrant a accepté quand le stage a quitté l'état PLANIFIE (hors annulation). */
    private static boolean accepte(Stage s) {
        return s.getEnseignant() != null
                && (s.getStatut() == StatutStage.EN_COURS
                    || s.getStatut() == StatutStage.TERMINE
                    || s.getStatut() == StatutStage.INTERROMPU);
    }

    /** Vue complète : admin et enseignant. */
    public static StageDTO from(Stage s) {
        return new StageDTO(s.getId(), s.getSujet(), s.getDescription(),
                s.getDateDebut(), s.getDateFin(), s.getStatut(),
                PersonneDTO.from(s.getEtudiant()),
                EntrepriseDTO.from(s.getEntreprise()),
                PersonneDTO.from(s.getEnseignant()),
                accepte(s),
                s.getDateSoutenance(), s.getStatutSoutenance());
    }

    /** Vue étudiant : l'encadrant provisoire (pas encore accepté) est masqué (NF02). */
    public static StageDTO pourEtudiant(Stage s) {
        boolean ok = accepte(s);
        return new StageDTO(s.getId(), s.getSujet(), s.getDescription(),
                s.getDateDebut(), s.getDateFin(), s.getStatut(),
                PersonneDTO.from(s.getEtudiant()),
                EntrepriseDTO.from(s.getEntreprise()),
                ok ? PersonneDTO.from(s.getEnseignant()) : null,
                ok,
                s.getDateSoutenance(), s.getStatutSoutenance());
    }
}
