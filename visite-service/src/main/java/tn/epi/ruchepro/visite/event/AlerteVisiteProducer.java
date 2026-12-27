package tn.epi.ruchepro.visite.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import tn.epi.ruchepro.visite.config.RabbitConfig;

/** Communication ASYNCHRONE : le producteur. */
@Component
public class AlerteVisiteProducer {

    private static final Logger log = LoggerFactory.getLogger(AlerteVisiteProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public AlerteVisiteProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * AFTER_COMMIT : on n'alerte que si la visite est vraiment enregistrée. Publier avant le commit
     * pourrait annoncer une visite finalement annulée.
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publier(AlerteVisiteEvent event) {
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, event);
            log.info("Alerte publiée pour la visite {}", event.visiteId());
        } catch (AmqpException e) {
            // La visite est déjà enregistrée : une panne de RabbitMQ ne doit pas la faire échouer.
            log.error("RabbitMQ indisponible, alerte de la visite {} non publiée", event.visiteId(), e);
        }
    }
}
