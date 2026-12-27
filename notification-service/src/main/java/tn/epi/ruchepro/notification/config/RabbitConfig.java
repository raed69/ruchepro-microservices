package tn.epi.ruchepro.notification.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Côté consommateur : déclare la queue et la relie à l'exchange. RabbitMQ les crée si besoin. */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "ruchepro.exchange";
    public static final String ROUTING_KEY = "visite.alerte";
    public static final String QUEUE = "notification.alertes";
    public static final String DLX = "ruchepro.dlx";
    public static final String DLQ = "notification.alertes.dlq";

    @Bean
    TopicExchange rucheproExchange() {
        return new TopicExchange(EXCHANGE);
    }

    /** Durable : les messages attendent dans la queue quand ce service est arrêté. */
    @Bean
    Queue alertesQueue() {
        return QueueBuilder.durable(QUEUE)
                .deadLetterExchange(DLX)
                .deadLetterRoutingKey(DLQ)
                .build();
    }

    /** Le binding : tout message de clé « visite.alerte » est copié dans la queue. */
    @Bean
    Binding alertesBinding(Queue alertesQueue, TopicExchange rucheproExchange) {
        return BindingBuilder.bind(alertesQueue).to(rucheproExchange).with(ROUTING_KEY);
    }

    // Dead letter : les messages impossibles à traiter sont gardés à part pour être analysés.

    @Bean
    DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX);
    }

    @Bean
    Queue deadLetterQueue() {
        return QueueBuilder.durable(DLQ).build();
    }

    @Bean
    Binding deadLetterBinding(Queue deadLetterQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).with(DLQ);
    }

    @Bean
    JacksonJsonMessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
