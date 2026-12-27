package tn.epi.ruchepro.notification.dto;

import java.time.Instant;

import tn.epi.ruchepro.notification.entity.StatutEnvoi;

public record NotificationResponse(Long id, Long visiteId, String destinataire, String sujet, String message,
                                   StatutEnvoi statut, Instant dateCreation, boolean lue) {
}
