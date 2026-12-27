package tn.epi.ruchepro.auth.dto;

import tn.epi.ruchepro.auth.entity.Role;

/** Vue publique d'un compte : sans le mot de passe, même haché. */
public record UtilisateurResponse(Long id, String nom, String email, Role role) {
}
