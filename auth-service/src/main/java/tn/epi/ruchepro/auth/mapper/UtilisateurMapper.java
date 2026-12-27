package tn.epi.ruchepro.auth.mapper;

import org.springframework.stereotype.Component;

import tn.epi.ruchepro.auth.dto.UtilisateurResponse;
import tn.epi.ruchepro.auth.entity.Utilisateur;

@Component
public class UtilisateurMapper {

    public UtilisateurResponse versResponse(Utilisateur u) {
        return new UtilisateurResponse(u.getId(), u.getNom(), u.getEmail(), u.getRole());
    }
}
