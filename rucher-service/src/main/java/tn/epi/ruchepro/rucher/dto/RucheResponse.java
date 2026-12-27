package tn.epi.ruchepro.rucher.dto;

import java.time.LocalDate;

import tn.epi.ruchepro.rucher.entity.StatutRuche;

/** Contient aussi le nom du rucher : visite-service l'affiche sans faire un deuxième appel. */
public record RucheResponse(Long id, String code, String typeRuche, LocalDate dateInstallation,
                            StatutRuche statut, Long rucherId, String rucherNom) {
}
