package tn.epi.ruchepro.visite.controller;

import java.util.List;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import tn.epi.ruchepro.visite.dto.VisiteDetailResponse;
import tn.epi.ruchepro.visite.dto.VisiteRequest;
import tn.epi.ruchepro.visite.dto.VisiteResponse;
import tn.epi.ruchepro.visite.service.UtilisateurCourant;
import tn.epi.ruchepro.visite.service.VisiteService;

@RestController
@RequestMapping("/api/visites")
@SecurityRequirement(name = "jwt")
public class VisiteController {

    private final VisiteService visiteService;

    public VisiteController(VisiteService visiteService) {
        this.visiteService = visiteService;
    }

    @GetMapping
    public List<VisiteResponse> lister(@RequestParam(required = false) Long rucheId, Authentication auth) {
        return visiteService.lister(rucheId, UtilisateurCourant.depuis(auth));
    }

    @GetMapping("/{id}")
    public VisiteDetailResponse trouver(@PathVariable Long id, Authentication auth) {
        return visiteService.trouver(id, UtilisateurCourant.depuis(auth));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VisiteResponse creer(@Valid @RequestBody VisiteRequest request, Authentication auth) {
        return visiteService.creer(request, UtilisateurCourant.depuis(auth));
    }
}
