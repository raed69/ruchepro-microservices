package tn.epi.ruchepro.visite.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import tn.epi.ruchepro.visite.entity.EtatSante;

/**
 * Boolean et Integer plutôt que boolean et int : un champ oublié vaut null et donne une erreur 400.
 * Avec les types primitifs, il vaudrait false ou 0 et déclencherait une fausse alerte.
 */
public record VisiteRequest(
        @NotNull Long rucheId,
        @NotNull @PastOrPresent LocalDate dateVisite,
        @NotNull EtatSante etatSante,
        @NotNull Boolean reinePresente,
        @NotNull @PositiveOrZero Integer reservesKg,
        @Size(max = 1000) String observations) {
}
