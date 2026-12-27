package tn.epi.ruchepro.visite.dto;

import tn.epi.ruchepro.visite.model.Ruche;

/** @param ruche informations venant de rucher-service, null si ce service n'a pas pu les fournir */
public record VisiteDetailResponse(VisiteResponse visite, Ruche ruche) {
}
