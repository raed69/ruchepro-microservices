package tn.epi.ruchepro.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Annuaire Eureka.
 *
 * Chaque service s'y enregistre sous son nom. La gateway et Feign demandent ensuite
 * « où est rucher-service ? » au lieu de connaître une adresse et un port écrits en dur.
 */
@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServiceApplication.class, args);
    }
}
