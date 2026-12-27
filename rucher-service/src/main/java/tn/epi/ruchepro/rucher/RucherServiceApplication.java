package tn.epi.ruchepro.rucher;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Microservice fonctionnel : les ruchers et les ruches qu'ils contiennent. */
@SpringBootApplication
public class RucherServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RucherServiceApplication.class, args);
    }
}
