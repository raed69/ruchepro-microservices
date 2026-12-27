package tn.epi.ruchepro.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record SigninRequest(
        @NotBlank String email,
        @NotBlank String motDePasse) {
}
