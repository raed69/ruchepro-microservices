package tn.epi.ruchepro.rucher.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import tn.epi.ruchepro.rucher.dto.RucheRequest;
import tn.epi.ruchepro.rucher.dto.RucheResponse;
import tn.epi.ruchepro.rucher.service.RucheService;
import tn.epi.ruchepro.rucher.service.UtilisateurCourant;

/** Accès direct à une ruche par son identifiant : c'est l'API que visite-service appellera avec Feign. */
@RestController
@RequestMapping("/api/ruches/{id}")
@SecurityRequirement(name = "jwt")
public class RucheController {

    private final RucheService rucheService;

    public RucheController(RucheService rucheService) {
        this.rucheService = rucheService;
    }

    @GetMapping
    public RucheResponse trouver(@PathVariable Long id, Authentication auth) {
        return rucheService.trouver(id, UtilisateurCourant.depuis(auth));
    }

    @PutMapping
    public RucheResponse modifier(@PathVariable Long id, @Valid @RequestBody RucheRequest request,
                                  Authentication auth) {
        return rucheService.modifier(id, request, UtilisateurCourant.depuis(auth));
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id, Authentication auth) {
        rucheService.supprimer(id, UtilisateurCourant.depuis(auth));
    }
}
