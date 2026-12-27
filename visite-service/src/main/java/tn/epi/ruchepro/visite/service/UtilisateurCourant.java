package tn.epi.ruchepro.visite.service;

import org.springframework.security.core.Authentication;

/**
 * Auteur de la requête, tel que décrit par son JWT. La couche service reçoit cet objet simple
 * au lieu de dépendre de Spring Security : les règles d'accès se testent sans serveur.
 */
public record UtilisateurCourant(String email, boolean admin) {

    public static UtilisateurCourant depuis(Authentication authentication) {
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        // getName() renvoie le claim « sub », c'est-à-dire l'email
        return new UtilisateurCourant(authentication.getName(), admin);
    }

    /** Règle métier : un APICULTEUR n'accède qu'à ses données, un ADMIN accède à tout. */
    public boolean peutAcceder(String proprietaireEmail) {
        return admin || email.equals(proprietaireEmail);
    }
}
