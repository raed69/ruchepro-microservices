package tn.epi.ruchepro.notification.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import tn.epi.ruchepro.notification.config.RabbitConfig;
import tn.epi.ruchepro.notification.event.AlerteVisiteEvent;
import tn.epi.ruchepro.notification.service.NotificationService;

/** Communication ASYNCHRONE : le consommateur. Il reçoit le message et délègue à la couche service. */
@Component
public class AlerteVisiteListener {

    private final NotificationService notificationService;

    public AlerteVisiteListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /** Le JSON est converti selon le type du paramètre. Une exception envoie le message en dead letter. */
    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void recevoir(AlerteVisiteEvent event) {
        notificationService.traiterAlerte(event);
    }
}
