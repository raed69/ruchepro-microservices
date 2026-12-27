package tn.epi.ruchepro.rucher.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import tn.epi.ruchepro.rucher.entity.StatutRuche;

public record RucheRequest(
        @NotBlank @Size(max = 30) String code,
        @NotBlank @Size(max = 50) String typeRuche,
        @NotNull @PastOrPresent LocalDate dateInstallation,
        @NotNull StatutRuche statut) {
}
