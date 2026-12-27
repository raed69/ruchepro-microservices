package tn.epi.ruchepro.rucher.controller;

import java.util.List;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import tn.epi.ruchepro.rucher.dto.RucheRequest;
import tn.epi.ruchepro.rucher.dto.RucheResponse;
import tn.epi.ruchepro.rucher.dto.RucherRequest;
import tn.epi.ruchepro.rucher.dto.RucherResponse;
import tn.epi.ruchepro.rucher.service.RucheService;
import tn.epi.ruchepro.rucher.service.RucherService;
import tn.epi.ruchepro.rucher.service.UtilisateurCourant;

@RestController
@RequestMapping("/api/ruchers")
@SecurityRequirement(name = "jwt")
public class RucherController {

    private final RucherService rucherService;
    private final RucheService rucheService;

    public RucherController(RucherService rucherService, RucheService rucheService) {
        this.rucherService = rucherService;
        this.rucheService = rucheService;
    }

    @GetMapping
    public List<RucherResponse> lister(Authentication auth) {
        return rucherService.lister(UtilisateurCourant.depuis(auth));
    }

    @GetMapping("/{id}")
    public RucherResponse trouver(@PathVariable Long id, Authentication auth) {
        return rucherService.trouver(id, UtilisateurCourant.depuis(auth));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RucherResponse creer(@Valid @RequestBody RucherRequest request, Authentication auth) {
        return rucherService.creer(request, UtilisateurCourant.depuis(auth));
    }

    @PutMapping("/{id}")
    public RucherResponse modifier(@PathVariable Long id, @Valid @RequestBody RucherRequest request,
                                   Authentication auth) {
        return rucherService.modifier(id, request, UtilisateurCourant.depuis(auth));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id, Authentication auth) {
        rucherService.supprimer(id, UtilisateurCourant.depuis(auth));
    }

    // Lister et créer passent par le rucher, car une ruche appartient toujours à un rucher.

    @GetMapping("/{id}/ruches")
    public List<RucheResponse> listerRuches(@PathVariable Long id, Authentication auth) {
        return rucheService.listerParRucher(id, UtilisateurCourant.depuis(auth));
    }

    @PostMapping("/{id}/ruches")
    @ResponseStatus(HttpStatus.CREATED)
    public RucheResponse creerRuche(@PathVariable Long id, @Valid @RequestBody RucheRequest request,
                                    Authentication auth) {
        return rucheService.creer(id, request, UtilisateurCourant.depuis(auth));
    }
}
