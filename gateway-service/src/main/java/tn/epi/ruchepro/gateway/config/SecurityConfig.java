package tn.epi.ruchepro.gateway.config;

import java.nio.charset.StandardCharsets;

import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Premier contrôle du JWT : une requête sans jeton valide est refusée (401) avant d'atteindre
 * les services. La gateway est réactive (WebFlux), d'où des classes différentes des autres services.
 *
 * Elle vérifie seulement que le jeton est authentique. Les rôles et la propriété des données
 * relèvent du métier : chaque service s'en charge.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                // Pas de cookie de session, donc pas de risque CSRF
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(auth -> auth
                        // Il faut pouvoir s'inscrire et se connecter avant d'avoir un jeton.
                        .pathMatchers(HttpMethod.POST,
                                "/auth-service/api/auth/signup", "/auth-service/api/auth/signin").permitAll()
                        .pathMatchers("/actuator/health").permitAll()
                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .build();
    }

    /** Même secret que auth-service, fourni aux deux par config-service. */
    @Bean
    ReactiveJwtDecoder jwtDecoder(@Value("${app.jwt.secret}") String secret) {
        SecretKeySpec cle = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return NimbusReactiveJwtDecoder.withSecretKey(cle).macAlgorithm(MacAlgorithm.HS256).build();
    }
}
