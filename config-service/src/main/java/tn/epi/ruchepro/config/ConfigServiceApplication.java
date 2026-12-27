package tn.epi.ruchepro.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Serveur de configuration centralisée.
 *
 * Les autres services viennent y lire leur configuration au démarrage : un réglage commun
 * (adresse d'Eureka, secret JWT) n'est donc écrit qu'une seule fois. C'est pourquoi ce
 * service doit être lancé en premier, et pourquoi il ne dépend pas d'Eureka.
 */
@SpringBootApplication
@EnableConfigServer
public class ConfigServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigServiceApplication.class, args);
    }
}
