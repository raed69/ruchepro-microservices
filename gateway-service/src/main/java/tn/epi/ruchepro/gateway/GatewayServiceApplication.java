package tn.epi.ruchepro.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée unique de l'application : le client ne connaît que le port 8888.
 *
 * Aucune route n'est déclarée dans le code. Elles sont créées automatiquement à partir de
 * l'annuaire Eureka (voir gateway-service.yml dans config-service) : c'est le routage dynamique.
 */
@SpringBootApplication
public class GatewayServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayServiceApplication.class, args);
    }
}
