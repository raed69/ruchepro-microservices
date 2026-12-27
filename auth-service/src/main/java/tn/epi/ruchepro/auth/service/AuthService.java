package tn.epi.ruchepro.auth.service;

import tn.epi.ruchepro.auth.dto.SigninRequest;
import tn.epi.ruchepro.auth.dto.SignupRequest;
import tn.epi.ruchepro.auth.dto.TokenResponse;
import tn.epi.ruchepro.auth.dto.UtilisateurResponse;

public interface AuthService {

    UtilisateurResponse inscrire(SignupRequest request);

    TokenResponse connecter(SigninRequest request);

    UtilisateurResponse trouverParEmail(String email);
}
