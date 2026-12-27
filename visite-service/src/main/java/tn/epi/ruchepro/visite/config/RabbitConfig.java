package tn.epi.ruchepro.visite.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Côté producteur : on publie dans un exchange, sans connaître la queue ni le consommateur.
 * La queue est déclarée par notification-service, qui en est le propriétaire.
 */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "ruchepro.exchange";
    public static final String ROUTING_KEY = "visite.alerte";

    @Bean
    TopicExchange rucheproExchange() {
        return new TopicExchange(EXCHANGE);
    }

    /** Messages en JSON, lisibles par n'importe quel service, au lieu de la sérialisation Java. */
    @Bean
    JacksonJsonMessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
