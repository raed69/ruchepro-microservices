package tn.epi.ruchepro.auth.service;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.epi.ruchepro.auth.dto.SigninRequest;
import tn.epi.ruchepro.auth.dto.SignupRequest;
import tn.epi.ruchepro.auth.dto.TokenResponse;
import tn.epi.ruchepro.auth.dto.UtilisateurResponse;
import tn.epi.ruchepro.auth.entity.Role;
import tn.epi.ruchepro.auth.entity.Utilisateur;
import tn.epi.ruchepro.auth.exception.EmailDejaUtiliseException;
import tn.epi.ruchepro.auth.exception.IdentifiantsInvalidesException;
import tn.epi.ruchepro.auth.exception.UtilisateurIntrouvableException;
import tn.epi.ruchepro.auth.mapper.UtilisateurMapper;
import tn.epi.ruchepro.auth.repository.UtilisateurRepository;

@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final UtilisateurRepository repository;
    private final UtilisateurMapper mapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UtilisateurRepository repository, UtilisateurMapper mapper,
                           PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.repository = repository;
        this.mapper = mapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public UtilisateurResponse inscrire(SignupRequest request) {
        String email = normaliser(request.email());
        if (repository.existsByEmail(email)) {
            throw new EmailDejaUtiliseException(email);
        }

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(request.nom().trim());
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(passwordEncoder.encode(request.motDePasse()));
        // Le rôle est imposé par le serveur, jamais choisi par le client.
        utilisateur.setRole(Role.APICULTEUR);
        return mapper.versResponse(repository.save(utilisateur));
    }

    @Override
    public TokenResponse connecter(SigninRequest request) {
        // Même exception dans les deux cas : la réponse ne doit pas révéler
        // si l'email possède un compte.
        Utilisateur utilisateur = repository.findByEmail(normaliser(request.email()))
                .filter(u -> passwordEncoder.matches(request.motDePasse(), u.getMotDePasse()))
                .orElseThrow(IdentifiantsInvalidesException::new);
        return jwtService.generer(utilisateur);
    }

    @Override
    public UtilisateurResponse trouverParEmail(String email) {
        return repository.findByEmail(email)
                .map(mapper::versResponse)
                .orElseThrow(UtilisateurIntrouvableException::new);
    }

    /** L'email identifie le propriétaire des données dans tous les services : une seule écriture possible. */
    private String normaliser(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
