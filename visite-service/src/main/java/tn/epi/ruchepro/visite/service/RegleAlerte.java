package tn.epi.ruchepro.visite.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import tn.epi.ruchepro.visite.entity.EtatSante;
import tn.epi.ruchepro.visite.entity.Visite;

/** Règle métier centrale, isolée dans sa propre classe pour être lue et testée facilement. */
@Component
public class RegleAlerte {

    static final int RESERVES_MIN_KG = 5;

    /** @return les problèmes constatés, ou vide si la visite est normale */
    public Optional<String> motif(Visite visite) {
        List<String> problemes = new ArrayList<>();
        if (visite.getEtatSante() == EtatSante.MALADE) {
            problemes.add("colonie malade");
        }
        if (!visite.isReinePresente()) {
            problemes.add("reine absente");
        }
        if (visite.getReservesKg() < RESERVES_MIN_KG) {
            problemes.add("réserves faibles (" + visite.getReservesKg() + " kg)");
        }
        return problemes.isEmpty() ? Optional.empty() : Optional.of(String.join(", ", problemes));
    }
}
