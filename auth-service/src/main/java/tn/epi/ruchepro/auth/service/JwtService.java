package tn.epi.ruchepro.auth.service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import tn.epi.ruchepro.auth.dto.TokenResponse;
import tn.epi.ruchepro.auth.entity.Utilisateur;

/** Fabrique le JWT remis après une connexion réussie. */
@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final Duration duree;

    public JwtService(JwtEncoder jwtEncoder, @Value("${app.jwt.duree}") Duration duree) {
        this.jwtEncoder = jwtEncoder;
        this.duree = duree;
    }

    public TokenResponse generer(Utilisateur utilisateur) {
        Instant maintenant = Instant.now();
        // Le contenu d'un JWT est signé mais lisible par tous : aucune donnée secrète ici.
        // L'email et les rôles évitent aux autres services d'interroger auth-service.
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(utilisateur.getEmail())
                .claim("nom", utilisateur.getNom())
                .claim("roles", List.of(utilisateur.getRole().name()))
                .issuedAt(maintenant)
                .expiresAt(maintenant.plus(duree))
                .build();
        // L'algorithme doit être précisé : l'encodeur choisit RS256 par défaut.
        JwsHeader entete = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(entete, claims)).getTokenValue();
        return new TokenResponse(token, duree.toSeconds());
    }
}
