package tn.epi.ruchepro.rucher.service;

import java.util.List;

import tn.epi.ruchepro.rucher.dto.RucherRequest;
import tn.epi.ruchepro.rucher.dto.RucherResponse;

public interface RucherService {

    List<RucherResponse> lister(UtilisateurCourant utilisateur);

    RucherResponse trouver(Long id, UtilisateurCourant utilisateur);

    RucherResponse creer(RucherRequest request, UtilisateurCourant utilisateur);

    RucherResponse modifier(Long id, RucherRequest request, UtilisateurCourant utilisateur);

    void supprimer(Long id, UtilisateurCourant utilisateur);
}
