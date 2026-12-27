package tn.epi.ruchepro.auth.service;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import tn.epi.ruchepro.auth.dto.SigninRequest;
import tn.epi.ruchepro.auth.dto.SignupRequest;
import tn.epi.ruchepro.auth.dto.TokenResponse;
import tn.epi.ruchepro.auth.entity.Role;
import tn.epi.ruchepro.auth.entity.Utilisateur;
import tn.epi.ruchepro.auth.exception.EmailDejaUtiliseException;
import tn.epi.ruchepro.auth.exception.IdentifiantsInvalidesException;
import tn.epi.ruchepro.auth.mapper.UtilisateurMapper;
import tn.epi.ruchepro.auth.repository.UtilisateurRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Règles d'inscription et de connexion, sans base de données ni serveur. */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UtilisateurRepository repository;
    @Mock
    private JwtService jwtService;

    // Coût minimal : BCrypt est lent par conception, inutile de ralentir les tests.
    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private AuthServiceImpl service;

    @BeforeEach
    void preparer() {
        service = new AuthServiceImpl(repository, new UtilisateurMapper(), encoder, jwtService);
    }

    @Test
    void inscriptionHacheLeMotDePasseEtImposeLeRoleApiculteur() {
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.inscrire(new SignupRequest("Ali", "Ali@Mail.tn", "motdepasse"));

        ArgumentCaptor<Utilisateur> captor = ArgumentCaptor.forClass(Utilisateur.class);
        verify(repository).save(captor.capture());
        Utilisateur enregistre = captor.getValue();
        assertThat(enregistre.getEmail()).isEqualTo("ali@mail.tn");
        assertThat(enregistre.getRole()).isEqualTo(Role.APICULTEUR);
        assertThat(enregistre.getMotDePasse()).isNotEqualTo("motdepasse");
        assertThat(encoder.matches("motdepasse", enregistre.getMotDePasse())).isTrue();
    }

    @Test
    void inscriptionRefuseUnEmailDejaUtilise() {
        when(repository.existsByEmail("ali@mail.tn")).thenReturn(true);

        assertThatThrownBy(() -> service.inscrire(new SignupRequest("Ali", "ali@mail.tn", "motdepasse")))
                .isInstanceOf(EmailDejaUtiliseException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void connexionRenvoieUnJeton() {
        Utilisateur ali = utilisateur();
        when(repository.findByEmail("ali@mail.tn")).thenReturn(Optional.of(ali));
        when(jwtService.generer(ali)).thenReturn(new TokenResponse("jeton", 3600));

        assertThat(service.connecter(new SigninRequest("ali@mail.tn", "motdepasse")).token()).isEqualTo("jeton");
    }

    @Test
    void emailInconnuEtMauvaisMotDePasseDonnentLeMemeMessage() {
        when(repository.findByEmail("ali@mail.tn")).thenReturn(Optional.of(utilisateur()));
        when(repository.findByEmail("inconnu@mail.tn")).thenReturn(Optional.empty());

        String message = "Email ou mot de passe incorrect";
        assertThatThrownBy(() -> service.connecter(new SigninRequest("ali@mail.tn", "faux")))
                .isInstanceOf(IdentifiantsInvalidesException.class).hasMessage(message);
        assertThatThrownBy(() -> service.connecter(new SigninRequest("inconnu@mail.tn", "motdepasse")))
                .isInstanceOf(IdentifiantsInvalidesException.class).hasMessage(message);
        verify(jwtService, never()).generer(any());
    }

    private Utilisateur utilisateur() {
        Utilisateur u = new Utilisateur();
        u.setEmail("ali@mail.tn");
        u.setMotDePasse(encoder.encode("motdepasse"));
        u.setRole(Role.APICULTEUR);
        return u;
    }
}
