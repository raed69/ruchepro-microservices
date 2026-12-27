package tn.epi.ruchepro.visite.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import tn.epi.ruchepro.visite.entity.EtatSante;
import tn.epi.ruchepro.visite.entity.Visite;

import static org.assertj.core.api.Assertions.assertThat;

class RegleAlerteTest {

    private final RegleAlerte regle = new RegleAlerte();

    @ParameterizedTest(name = "{0}, reine={1}, {2} kg -> alerte={3}")
    @CsvSource({
            "BON,    true,  10, false",
            "MOYEN,  true,  10, false",
            "BON,    true,  5,  false", // limite : 5 kg suffisent
            "BON,    true,  4,  true",
            "MALADE, true,  10, true",
            "BON,    false, 10, true",
            "MALADE, false, 0,  true"
    })
    void alerteSelonLaVisite(EtatSante etat, boolean reine, int reserves, boolean alerte) {
        assertThat(regle.motif(visite(etat, reine, reserves)).isPresent()).isEqualTo(alerte);
    }

    @Test
    void leMotifCiteTousLesProblemes() {
        assertThat(regle.motif(visite(EtatSante.MALADE, false, 2)))
                .hasValue("colonie malade, reine absente, réserves faibles (2 kg)");
    }

    private Visite visite(EtatSante etat, boolean reine, int reserves) {
        Visite v = new Visite();
        v.setEtatSante(etat);
        v.setReinePresente(reine);
        v.setReservesKg(reserves);
        return v;
    }
}
