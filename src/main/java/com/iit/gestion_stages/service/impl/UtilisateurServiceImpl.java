package com.iit.gestion_stages.service.impl;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.gestion_stages.exception.ForbiddenOperationException;
import com.iit.gestion_stages.model.Utilisateur;
import com.iit.gestion_stages.repository.UtilisateurRepository;
import com.iit.gestion_stages.service.IUtilisateurService;

@Service
@Transactional(readOnly = true)
public class UtilisateurServiceImpl
        implements IUtilisateurService {

    private final UtilisateurRepository utilisateurRepos;

    public UtilisateurServiceImpl(
            UtilisateurRepository utilisateurRepos) {

        this.utilisateurRepos = utilisateurRepos;
    }

    @Override
    public Utilisateur getUtilisateurConnecte() {

        Authentication auth = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (auth == null
                || !auth.isAuthenticated()
                || auth instanceof AnonymousAuthenticationToken) {

            throw new ForbiddenOperationException(
                    "Utilisateur non authentifie.");
        }

        return utilisateurRepos
                .findByEmail(auth.getName())
                .orElseThrow(() ->
                    new ForbiddenOperationException(
                        "Utilisateur non reconnu."));
    }
}