package tn.epi.ruchepro.auth.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import tn.epi.ruchepro.auth.entity.Role;
import tn.epi.ruchepro.auth.entity.Utilisateur;
import tn.epi.ruchepro.auth.repository.UtilisateurRepository;

/**
 * Crée le compte ADMIN au premier démarrage. L'inscription ne donne que le rôle APICULTEUR,
 * et une migration Flyway publierait le hash du mot de passe dans le dépôt.
 */
@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UtilisateurRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String motDePasse;

    public AdminInitializer(UtilisateurRepository repository, PasswordEncoder passwordEncoder,
                            @Value("${app.admin.email}") String email,
                            @Value("${app.admin.mot-de-passe}") String motDePasse) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.email = email.trim().toLowerCase(java.util.Locale.ROOT);
        this.motDePasse = motDePasse;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repository.existsByEmail(email)) {
            return;
        }
        Utilisateur admin = new Utilisateur();
        admin.setNom("Administrateur");
        admin.setEmail(email);
        admin.setMotDePasse(passwordEncoder.encode(motDePasse));
        admin.setRole(Role.ADMIN);
        repository.save(admin);
        log.info("Compte ADMIN créé : {}", email);
    }
}
