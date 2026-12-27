package tn.epi.ruchepro.auth.dto;

/** @param expiresIn durée de validité du jeton, en secondes */
public record TokenResponse(String token, long expiresIn) {
}
