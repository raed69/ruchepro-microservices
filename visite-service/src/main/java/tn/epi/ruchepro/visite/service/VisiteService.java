package tn.epi.ruchepro.visite.service;

import java.util.List;

import tn.epi.ruchepro.visite.dto.VisiteDetailResponse;
import tn.epi.ruchepro.visite.dto.VisiteRequest;
import tn.epi.ruchepro.visite.dto.VisiteResponse;

public interface VisiteService {

    /** @param rucheId filtre facultatif, null pour toutes les ruches */
    List<VisiteResponse> lister(Long rucheId, UtilisateurCourant utilisateur);

    VisiteDetailResponse trouver(Long id, UtilisateurCourant utilisateur);

    VisiteResponse creer(VisiteRequest request, UtilisateurCourant utilisateur);
}
