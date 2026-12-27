package tn.epi.ruchepro.rucher.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.epi.ruchepro.rucher.dto.RucheRequest;
import tn.epi.ruchepro.rucher.dto.RucheResponse;
import tn.epi.ruchepro.rucher.entity.Ruche;
import tn.epi.ruchepro.rucher.entity.Rucher;
import tn.epi.ruchepro.rucher.exception.CodeRucheDejaUtiliseException;
import tn.epi.ruchepro.rucher.exception.RessourceIntrouvableException;
import tn.epi.ruchepro.rucher.mapper.RucheMapper;
import tn.epi.ruchepro.rucher.repository.RucheRepository;
import tn.epi.ruchepro.rucher.repository.RucherRepository;

/** Une ruche n'a pas de propriétaire propre : les droits sont toujours ceux de son rucher. */
@Service
@Transactional(readOnly = true)
public class RucheServiceImpl implements RucheService {

    private final RucheRepository rucheRepository;
    private final RucherRepository rucherRepository;
    private final RucheMapper mapper;

    public RucheServiceImpl(RucheRepository rucheRepository, RucherRepository rucherRepository, RucheMapper mapper) {
        this.rucheRepository = rucheRepository;
        this.rucherRepository = rucherRepository;
        this.mapper = mapper;
    }

    @Override
    public List<RucheResponse> listerParRucher(Long rucherId, UtilisateurCourant utilisateur) {
        // Vérifie d'abord l'accès : une liste vide ferait croire que le rucher existe.
        chargerRucherAccessible(rucherId, utilisateur);
        return rucheRepository.findByRucherId(rucherId).stream().map(mapper::versResponse).toList();
    }

    @Override
    public RucheResponse trouver(Long id, UtilisateurCourant utilisateur) {
        return mapper.versResponse(chargerRucheAccessible(id, utilisateur));
    }

    @Override
    @Transactional
    public RucheResponse creer(Long rucherId, RucheRequest request, UtilisateurCourant utilisateur) {
        Rucher rucher = chargerRucherAccessible(rucherId, utilisateur);
        String code = request.code().trim();
        if (rucheRepository.existsByRucherIdAndCode(rucherId, code)) {
            throw new CodeRucheDejaUtiliseException(code);
        }
        Ruche ruche = new Ruche();
        mapper.copier(request, ruche);
        ruche.setRucher(rucher);
        return mapper.versResponse(rucheRepository.save(ruche));
    }

    @Override
    @Transactional
    public RucheResponse modifier(Long id, RucheRequest request, UtilisateurCourant utilisateur) {
        Ruche ruche = chargerRucheAccessible(id, utilisateur);
        String code = request.code().trim();
        if (rucheRepository.existsByRucherIdAndCodeAndIdNot(ruche.getRucher().getId(), code, id)) {
            throw new CodeRucheDejaUtiliseException(code);
        }
        mapper.copier(request, ruche);
        return mapper.versResponse(ruche);
    }

    @Override
    @Transactional
    public void supprimer(Long id, UtilisateurCourant utilisateur) {
        rucheRepository.delete(chargerRucheAccessible(id, utilisateur));
    }

    private Rucher chargerRucherAccessible(Long id, UtilisateurCourant utilisateur) {
        return rucherRepository.findById(id)
                .filter(r -> utilisateur.peutAcceder(r.getProprietaireEmail()))
                .orElseThrow(() -> new RessourceIntrouvableException("Rucher " + id + " introuvable"));
    }

    private Ruche chargerRucheAccessible(Long id, UtilisateurCourant utilisateur) {
        return rucheRepository.findById(id)
                .filter(r -> utilisateur.peutAcceder(r.getRucher().getProprietaireEmail()))
                .orElseThrow(() -> new RessourceIntrouvableException("Ruche " + id + " introuvable"));
    }
}
