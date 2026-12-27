package tn.epi.ruchepro.notification.service;

import java.util.List;

import tn.epi.ruchepro.notification.dto.NotificationResponse;
import tn.epi.ruchepro.notification.event.AlerteVisiteEvent;

public interface NotificationService {

    void traiterAlerte(AlerteVisiteEvent event);

    List<NotificationResponse> lister(UtilisateurCourant utilisateur);

    NotificationResponse marquerLue(Long id, UtilisateurCourant utilisateur);
}
