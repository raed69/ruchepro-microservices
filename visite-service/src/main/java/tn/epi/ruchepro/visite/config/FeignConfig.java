package tn.epi.ruchepro.visite.config;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

@Configuration
public class FeignConfig {

    /**
     * Recopie le jeton de l'utilisateur dans l'appel vers rucher-service. Sans lui, la réponse serait 401.
     * rucher-service applique ainsi ses propres règles : la ruche d'un autre apiculteur donne 404.
     */
    @Bean
    RequestInterceptor propagationDuJeton() {
        return requete -> {
            if (SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken jeton) {
                requete.header(HttpHeaders.AUTHORIZATION, "Bearer " + jeton.getToken().getTokenValue());
            }
        };
    }
}
