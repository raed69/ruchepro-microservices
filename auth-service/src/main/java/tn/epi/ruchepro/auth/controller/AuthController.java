package tn.epi.ruchepro.auth.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import tn.epi.ruchepro.auth.dto.SigninRequest;
import tn.epi.ruchepro.auth.dto.SignupRequest;
import tn.epi.ruchepro.auth.dto.TokenResponse;
import tn.epi.ruchepro.auth.dto.UtilisateurResponse;
import tn.epi.ruchepro.auth.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurResponse signup(@Valid @RequestBody SignupRequest request) {
        return authService.inscrire(request);
    }

    @PostMapping("/signin")
    public TokenResponse signin(@Valid @RequestBody SigninRequest request) {
        return authService.connecter(request);
    }

    /** L'identité vient du jeton déjà vérifié par Spring Security, pas d'un paramètre du client. */
    @GetMapping("/me")
    @SecurityRequirement(name = "jwt")
    public UtilisateurResponse me(@AuthenticationPrincipal Jwt jwt) {
        return authService.trouverParEmail(jwt.getSubject());
    }
}
