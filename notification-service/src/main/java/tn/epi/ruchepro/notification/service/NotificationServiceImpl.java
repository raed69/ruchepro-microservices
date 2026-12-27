package tn.epi.ruchepro.notification.service;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.epi.ruchepro.notification.dto.NotificationResponse;
import tn.epi.ruchepro.notification.entity.Notification;
import tn.epi.ruchepro.notification.entity.StatutEnvoi;
import tn.epi.ruchepro.notification.event.AlerteVisiteEvent;
import tn.epi.ruchepro.notification.exception.RessourceIntrouvableException;
import tn.epi.ruchepro.notification.mapper.NotificationMapper;
import tn.epi.ruchepro.notification.repository.NotificationRepository;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationRepository repository;
    private final NotificationMapper mapper;
    private final EmailService emailService;

    public NotificationServiceImpl(NotificationRepository repository, NotificationMapper mapper,
                                   EmailService emailService) {
        this.repository = repository;
        this.mapper = mapper;
        this.emailService = emailService;
    }

    // Pas de @Transactional : l'envoi d'un email peut être lent, et save() ouvre sa propre transaction.
    @Override
    public void traiterAlerte(AlerteVisiteEvent event) {
        if (event.eventId() == null || event.visiteId() == null || event.destinataire() == null) {
            throw new IllegalArgumentException("Alerte incomplète : " + event);
        }
        // RabbitMQ garantit « au moins une fois » : un même message peut donc arriver deux fois.
        if (repository.existsByEventId(event.eventId())) {
            log.info("Alerte {} déjà traitée, ignorée", event.eventId());
            return;
        }

        Notification notification = new Notification();
        notification.setEventId(event.eventId());
        notification.setVisiteId(event.visiteId());
        notification.setDestinataire(event.destinataire());
        notification.setSujet("Alerte sanitaire : ruche " + event.codeRuche());
        notification.setMessage("La visite n° " + event.visiteId() + " de la ruche " + event.codeRuche()
                + " signale : " + event.motif() + ".");
        notification.setDateCreation(Instant.now());
        notification.setStatut(envoyerEmail(notification));
        repository.save(notification);
    }

    /** Un serveur mail en panne ne doit pas faire perdre l'alerte : on l'enregistre avec le statut ECHEC. */
    private StatutEnvoi envoyerEmail(Notification n) {
        try {
            emailService.envoyer(n.getDestinataire(), n.getSujet(), n.getMessage());
            return StatutEnvoi.ENVOYEE;
        } catch (MailException e) {
            log.error("Email non envoyé pour la visite {}", n.getVisiteId(), e);
            return StatutEnvoi.ECHEC;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> lister(UtilisateurCourant utilisateur) {
        List<Notification> notifications = utilisateur.admin()
                ? repository.findAllByOrderByDateCreationDesc()
                : repository.findByDestinataireOrderByDateCreationDesc(utilisateur.email());
        return notifications.stream().map(mapper::versResponse).toList();
    }

    /** Réservé au destinataire, même pour un ADMIN : « lue » signifie lue par la personne concernée. */
    @Override
    @Transactional
    public NotificationResponse marquerLue(Long id, UtilisateurCourant utilisateur) {
        Notification notification = repository.findById(id)
                .filter(n -> n.getDestinataire().equals(utilisateur.email()))
                .orElseThrow(() -> new RessourceIntrouvableException("Notification " + id + " introuvable"));
        notification.setLue(true);
        return mapper.versResponse(notification);
    }
}
