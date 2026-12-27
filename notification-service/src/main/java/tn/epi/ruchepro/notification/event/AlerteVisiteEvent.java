package tn.epi.ruchepro.notification.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Copie locale du message publié par visite-service. Les deux services partagent un format JSON,
 * pas une classe : chacun peut évoluer et être déployé séparément.
 */
public record AlerteVisiteEvent(UUID eventId, Long visiteId, Long rucheId, String codeRuche,
                                String destinataire, String motif, Instant dateAlerte) {
}
