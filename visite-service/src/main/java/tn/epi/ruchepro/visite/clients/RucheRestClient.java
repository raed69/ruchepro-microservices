package tn.epi.ruchepro.visite.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import tn.epi.ruchepro.visite.model.Ruche;

/**
 * Communication SYNCHRONE. On écrit seulement l'interface, Feign génère l'appel HTTP.
 * « rucher-service » est un nom dans Eureka, pas une adresse : l'instance est choisie à chaque
 * appel, avec répartition de charge s'il y en a plusieurs.
 */
@FeignClient(name = "rucher-service")
public interface RucheRestClient {

    @GetMapping("/api/ruches/{id}")
    Ruche trouverRuche(@PathVariable("id") Long id);
}
