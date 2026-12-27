package tn.epi.ruchepro.rucher.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Pas de champ propriétaire : il vient du JWT, sinon on pourrait créer un rucher au nom d'un autre. */
public record RucherRequest(
        @NotBlank @Size(max = 100) String nom,
        @NotBlank @Size(max = 200) String localisation) {
}
