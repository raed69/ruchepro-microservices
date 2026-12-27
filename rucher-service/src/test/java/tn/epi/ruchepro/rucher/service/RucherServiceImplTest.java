package tn.epi.ruchepro.rucher.service;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.epi.ruchepro.rucher.dto.RucherRequest;
import tn.epi.ruchepro.rucher.entity.Rucher;
import tn.epi.ruchepro.rucher.exception.RessourceIntrouvableException;
import tn.epi.ruchepro.rucher.mapper.RucherMapper;
import tn.epi.ruchepro.rucher.repository.RucherRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Règle métier principale : chacun ses ruchers, sauf l'ADMIN qui voit tout. */
@ExtendWith(MockitoExtension.class)
class RucherServiceImplTest {

    private static final UtilisateurCourant ALI = new UtilisateurCourant("ali@mail.tn", false);
    private static final UtilisateurCourant SAMI = new UtilisateurCourant("sami@mail.tn", false);
    private static final UtilisateurCourant ADMIN = new UtilisateurCourant("admin@mail.tn", true);

    @Mock
    private RucherRepository repository;
    private RucherServiceImpl service;

    @BeforeEach
    void preparer() {
        service = new RucherServiceImpl(repository, new RucherMapper());
    }

    @Test
    void leProprietaireVientDeLUtilisateurConnecte() {
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        assertThat(service.creer(new RucherRequest("Nord", "Sousse"), ALI).proprietaireEmail())
                .isEqualTo("ali@mail.tn");
    }

    @Test
    void leProprietaireEtLAdminAccedentAuRucher() {
        when(repository.findById(1L)).thenReturn(Optional.of(rucherDeAli()));

        assertThat(service.trouver(1L, ALI).nom()).isEqualTo("Nord");
        assertThat(service.trouver(1L, ADMIN).nom()).isEqualTo("Nord");
    }

    @Test
    void unAutreApiculteurNePeutNiLireNiModifierNiSupprimer() {
        Rucher rucher = rucherDeAli();
        when(repository.findById(1L)).thenReturn(Optional.of(rucher));

        assertThatThrownBy(() -> service.trouver(1L, SAMI)).isInstanceOf(RessourceIntrouvableException.class);
        assertThatThrownBy(() -> service.modifier(1L, new RucherRequest("X", "Y"), SAMI))
                .isInstanceOf(RessourceIntrouvableException.class);
        assertThatThrownBy(() -> service.supprimer(1L, SAMI)).isInstanceOf(RessourceIntrouvableException.class);
        assertThat(rucher.getNom()).isEqualTo("Nord");
        verify(repository, never()).delete(any());
    }

    @Test
    void unApiculteurNeListeQueSesRuchers() {
        when(repository.findByProprietaireEmail("ali@mail.tn")).thenReturn(List.of(rucherDeAli()));

        assertThat(service.lister(ALI)).hasSize(1);
        verify(repository, never()).findAll();
    }

    private Rucher rucherDeAli() {
        Rucher r = new Rucher();
        r.setId(1L);
        r.setNom("Nord");
        r.setLocalisation("Sousse");
        r.setProprietaireEmail("ali@mail.tn");
        return r;
    }
}
