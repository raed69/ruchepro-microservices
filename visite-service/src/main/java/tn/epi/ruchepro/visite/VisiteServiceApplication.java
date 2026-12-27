package tn.epi.ruchepro.visite;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Microservice fonctionnel : les visites d'inspection. Il utilise les deux communications :
 * synchrone vers rucher-service (Feign), asynchrone vers notification-service (RabbitMQ).
 */
@SpringBootApplication
@EnableFeignClients
public class VisiteServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(VisiteServiceApplication.class, args);
    }
}
