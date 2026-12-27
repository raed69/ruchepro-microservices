package tn.epi.ruchepro.rucher.service;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.epi.ruchepro.rucher.dto.RucheRequest;
import tn.epi.ruchepro.rucher.dto.RucheResponse;
import tn.epi.ruchepro.rucher.entity.Ruche;
import tn.epi.ruchepro.rucher.entity.Rucher;
import tn.epi.ruchepro.rucher.entity.StatutRuche;
import tn.epi.ruchepro.rucher.exception.CodeRucheDejaUtiliseException;
import tn.epi.ruchepro.rucher.exception.RessourceIntrouvableException;
import tn.epi.ruchepro.rucher.mapper.RucheMapper;
import tn.epi.ruchepro.rucher.repository.RucheRepository;
import tn.epi.ruchepro.rucher.repository.RucherRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Règles des ruches : code unique dans un rucher, droits hérités du rucher. */
@ExtendWith(MockitoExtension.class)
class RucheServiceImplTest {

    private static final UtilisateurCourant ALI = new UtilisateurCourant("ali@mail.tn", false);
    private static final UtilisateurCourant SAMI = new UtilisateurCourant("sami@mail.tn", false);
    private static final RucheRequest DEMANDE =
            new RucheRequest("R1", "Dadant", LocalDate.of(2026, 3, 1), StatutRuche.ACTIVE);

    @Mock
    private RucheRepository rucheRepository;
    @Mock
    private RucherRepository rucherRepository;
    private RucheServiceImpl service;
    private Rucher rucher;

    @BeforeEach
    void preparer() {
        service = new RucheServiceImpl(rucheRepository, rucherRepository, new RucheMapper());
        rucher = new Rucher();
        rucher.setId(1L);
        rucher.setNom("Nord");
        rucher.setProprietaireEmail("ali@mail.tn");
    }

    @Test
    void creationDansSonRucher() {
        when(rucherRepository.findById(1L)).thenReturn(Optional.of(rucher));
        when(rucheRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        RucheResponse reponse = service.creer(1L, DEMANDE, ALI);

        assertThat(reponse.code()).isEqualTo("R1");
        assertThat(reponse.rucherNom()).isEqualTo("Nord");
    }

    @Test
    void codeEnDoubleRefuse() {
        when(rucherRepository.findById(1L)).thenReturn(Optional.of(rucher));
        when(rucheRepository.existsByRucherIdAndCode(1L, "R1")).thenReturn(true);

        assertThatThrownBy(() -> service.creer(1L, DEMANDE, ALI)).isInstanceOf(CodeRucheDejaUtiliseException.class);
        verify(rucheRepository, never()).save(any());
    }

    @Test
    void ruchePuisRucherDUnAutreSontIntrouvables() {
        Ruche ruche = new Ruche();
        ruche.setRucher(rucher);
        when(rucheRepository.findById(5L)).thenReturn(Optional.of(ruche));
        when(rucherRepository.findById(1L)).thenReturn(Optional.of(rucher));

        assertThatThrownBy(() -> service.trouver(5L, SAMI)).isInstanceOf(RessourceIntrouvableException.class);
        assertThatThrownBy(() -> service.creer(1L, DEMANDE, SAMI)).isInstanceOf(RessourceIntrouvableException.class);
    }
}
