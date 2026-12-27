package tn.epi.ruchepro.visite.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Message envoyé à RabbitMQ. Il contient tout ce qu'il faut pour rédiger l'alerte :
 * le consommateur n'a pas besoin de rappeler visite-service.
 *
 * @param eventId identifiant unique, qui permet au consommateur d'ignorer un message reçu deux fois
 */
public record AlerteVisiteEvent(UUID eventId, Long visiteId, Long rucheId, String codeRuche,
                                String destinataire, String motif, Instant dateAlerte) {
}
