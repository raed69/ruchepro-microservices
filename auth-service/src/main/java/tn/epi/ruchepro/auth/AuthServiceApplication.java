package tn.epi.ruchepro.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microservice de sécurité : il gère les comptes et délivre les JWT.
 * Les autres services ne l'appellent jamais, ils vérifient eux-mêmes la signature du jeton.
 */
@SpringBootApplication
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
