package tn.epi.ruchepro.rucher.service;

import java.util.List;

import tn.epi.ruchepro.rucher.dto.RucheRequest;
import tn.epi.ruchepro.rucher.dto.RucheResponse;

public interface RucheService {

    List<RucheResponse> listerParRucher(Long rucherId, UtilisateurCourant utilisateur);

    RucheResponse trouver(Long id, UtilisateurCourant utilisateur);

    RucheResponse creer(Long rucherId, RucheRequest request, UtilisateurCourant utilisateur);

    RucheResponse modifier(Long id, RucheRequest request, UtilisateurCourant utilisateur);

    void supprimer(Long id, UtilisateurCourant utilisateur);
}
