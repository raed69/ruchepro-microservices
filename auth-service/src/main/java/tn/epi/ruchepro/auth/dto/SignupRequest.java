package tn.epi.ruchepro.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Données d'inscription. Il n'y a volontairement pas de champ « role » :
 * sinon n'importe qui pourrait s'inscrire comme ADMIN.
 */
public record SignupRequest(
        @NotBlank @Size(max = 100) String nom,
        @NotBlank @Email @Size(max = 150) String email,
        // BCrypt n'accepte pas plus de 72 octets
        @NotBlank @Size(min = 8, max = 72) String motDePasse) {
}
