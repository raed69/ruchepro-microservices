package tn.epi.ruchepro.visite.service;

import java.time.LocalDate;
import java.util.Optional;

import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import tn.epi.ruchepro.visite.clients.RucheRestClient;
import tn.epi.ruchepro.visite.dto.VisiteRequest;
import tn.epi.ruchepro.visite.entity.EtatSante;
import tn.epi.ruchepro.visite.entity.Visite;
import tn.epi.ruchepro.visite.event.AlerteVisiteEvent;
import tn.epi.ruchepro.visite.exception.RessourceIntrouvableException;
import tn.epi.ruchepro.visite.exception.RucheInactiveException;
import tn.epi.ruchepro.visite.exception.ServiceDistantIndisponibleException;
import tn.epi.ruchepro.visite.mapper.VisiteMapper;
import tn.epi.ruchepro.visite.model.Ruche;
import tn.epi.ruchepro.visite.repository.VisiteRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Création et consultation d'une visite, avec rucher-service simulé. */
@ExtendWith(MockitoExtension.class)
class VisiteServiceImplTest {

    private static final UtilisateurCourant ALI = new UtilisateurCourant("ali@mail.tn", false);
    private static final UtilisateurCourant SAMI = new UtilisateurCourant("sami@mail.tn", false);

    @Mock
    private VisiteRepository repository;
    @Mock
    private RucheRestClient client;
    @Mock
    private ApplicationEventPublisher publisher;
    private VisiteServiceImpl service;

    @BeforeEach
    void preparer() {
        service = new VisiteServiceImpl(repository, new VisiteMapper(), client, new RegleAlerte(), publisher);
    }

    @Test
    void visiteNormaleSansAlerte() {
        when(client.trouverRuche(7L)).thenReturn(ruche("ACTIVE"));

        assertThat(service.creer(demande(EtatSante.BON), ALI).apiculteurEmail()).isEqualTo("ali@mail.tn");
        verify(repository).save(any());
        verifyNoInteractions(publisher);
    }

    @Test
    void visiteMaladePublieUneAlertePourLAuteur() {
        when(client.trouverRuche(7L)).thenReturn(ruche("ACTIVE"));

        service.creer(demande(EtatSante.MALADE), ALI);

        ArgumentCaptor<AlerteVisiteEvent> captor = ArgumentCaptor.forClass(AlerteVisiteEvent.class);
        verify(publisher).publishEvent(captor.capture());
        assertThat(captor.getValue().destinataire()).isEqualTo("ali@mail.tn");
        assertThat(captor.getValue().codeRuche()).isEqualTo("R1");
        assertThat(captor.getValue().eventId()).isNotNull();
    }

    @Test
    void rucheInactiveInexistanteOuServiceEnPanne() {
        when(client.trouverRuche(7L)).thenReturn(ruche("INACTIVE"))
                .thenThrow(mock(FeignException.NotFound.class))
                .thenThrow(mock(FeignException.ServiceUnavailable.class));

        assertThatThrownBy(() -> service.creer(demande(EtatSante.BON), ALI))
                .isInstanceOf(RucheInactiveException.class);
        assertThatThrownBy(() -> service.creer(demande(EtatSante.BON), ALI))
                .isInstanceOf(RessourceIntrouvableException.class);
        assertThatThrownBy(() -> service.creer(demande(EtatSante.BON), ALI))
                .isInstanceOf(ServiceDistantIndisponibleException.class);
        verifyNoInteractions(repository, publisher);
    }

    @Test
    void leDetailResteDisponibleSiRucherServiceEstEnPanne() {
        when(repository.findById(1L)).thenReturn(Optional.of(visiteDeAli()));
        when(client.trouverRuche(7L)).thenThrow(mock(FeignException.ServiceUnavailable.class));

        assertThat(service.trouver(1L, ALI).ruche()).isNull();
    }

    @Test
    void laVisiteDUnAutreEstIntrouvable() {
        when(repository.findById(1L)).thenReturn(Optional.of(visiteDeAli()));

        assertThatThrownBy(() -> service.trouver(1L, SAMI)).isInstanceOf(RessourceIntrouvableException.class);
    }

    private VisiteRequest demande(EtatSante etat) {
        return new VisiteRequest(7L, LocalDate.of(2026, 12, 1), etat, true, 12, null);
    }

    private Ruche ruche(String statut) {
        return new Ruche(7L, "R1", statut, 1L, "Nord");
    }

    private Visite visiteDeAli() {
        Visite v = new VisiteMapper().versEntite(demande(EtatSante.BON));
        v.setApiculteurEmail("ali@mail.tn");
        return v;
    }
}
