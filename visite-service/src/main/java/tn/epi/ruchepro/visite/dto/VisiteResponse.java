package tn.epi.ruchepro.visite.dto;

import java.time.LocalDate;

import tn.epi.ruchepro.visite.entity.EtatSante;

public record VisiteResponse(Long id, Long rucheId, LocalDate dateVisite, EtatSante etatSante,
                             boolean reinePresente, int reservesKg, String observations,
                             String apiculteurEmail) {
}
