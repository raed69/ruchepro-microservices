package tn.epi.ruchepro.notification.service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;

import tn.epi.ruchepro.notification.entity.Notification;
import tn.epi.ruchepro.notification.entity.StatutEnvoi;
import tn.epi.ruchepro.notification.event.AlerteVisiteEvent;
import tn.epi.ruchepro.notification.exception.RessourceIntrouvableException;
import tn.epi.ruchepro.notification.mapper.NotificationMapper;
import tn.epi.ruchepro.notification.repository.NotificationRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Traitement d'une alerte : email, enregistrement, doublons et pannes. */
@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository repository;
    @Mock
    private EmailService emailService;
    private NotificationServiceImpl service;

    @BeforeEach
    void preparer() {
        service = new NotificationServiceImpl(repository, new NotificationMapper(), emailService);
    }

    @Test
    void alerteEnvoyeePuisEnregistree() {
        service.traiterAlerte(alerte());

        verify(emailService).envoyer(eq("ali@mail.tn"), contains("R1"), contains("colonie malade"));
        assertThat(enregistree().getStatut()).isEqualTo(StatutEnvoi.ENVOYEE);
    }

    @Test
    void echecDuMailEnregistreQuandMemeLaNotification() {
        doThrow(new MailSendException("SMTP arrêté")).when(emailService).envoyer(any(), any(), any());

        service.traiterAlerte(alerte());

        assertThat(enregistree().getStatut()).isEqualTo(StatutEnvoi.ECHEC);
    }

    @Test
    void messageRecuDeuxFoisIgnore() {
        AlerteVisiteEvent event = alerte();
        when(repository.existsByEventId(event.eventId())).thenReturn(true);

        service.traiterAlerte(event);

        verifyNoInteractions(emailService);
        verify(repository, never()).save(any());
    }

    @Test
    void messageIncompletRefuse() {
        AlerteVisiteEvent invalide = new AlerteVisiteEvent(null, null, null, null, null, null, null);

        assertThatThrownBy(() -> service.traiterAlerte(invalide)).isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(emailService, repository);
    }

    @Test
    void seulLeDestinatairePeutMarquerLue() {
        Notification n = new Notification();
        n.setDestinataire("ali@mail.tn");
        when(repository.findById(1L)).thenReturn(Optional.of(n));

        assertThatThrownBy(() -> service.marquerLue(1L, new UtilisateurCourant("admin@mail.tn", true)))
                .isInstanceOf(RessourceIntrouvableException.class);
        assertThat(service.marquerLue(1L, new UtilisateurCourant("ali@mail.tn", false)).lue()).isTrue();
    }

    private Notification enregistree() {
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(repository).save(captor.capture());
        return captor.getValue();
    }

    private AlerteVisiteEvent alerte() {
        return new AlerteVisiteEvent(UUID.randomUUID(), 3L, 7L, "R1", "ali@mail.tn", "colonie malade", Instant.now());
    }
}
