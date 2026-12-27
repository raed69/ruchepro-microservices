package tn.epi.ruchepro.notification.mapper;

import org.springframework.stereotype.Component;

import tn.epi.ruchepro.notification.dto.NotificationResponse;
import tn.epi.ruchepro.notification.entity.Notification;

@Component
public class NotificationMapper {

    public NotificationResponse versResponse(Notification n) {
        return new NotificationResponse(n.getId(), n.getVisiteId(), n.getDestinataire(), n.getSujet(),
                n.getMessage(), n.getStatut(), n.getDateCreation(), n.isLue());
    }
}
