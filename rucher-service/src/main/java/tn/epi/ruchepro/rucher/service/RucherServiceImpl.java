package tn.epi.ruchepro.rucher.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.epi.ruchepro.rucher.dto.RucherRequest;
import tn.epi.ruchepro.rucher.dto.RucherResponse;
import tn.epi.ruchepro.rucher.entity.Rucher;
import tn.epi.ruchepro.rucher.exception.RessourceIntrouvableException;
import tn.epi.ruchepro.rucher.mapper.RucherMapper;
import tn.epi.ruchepro.rucher.repository.RucherRepository;

@Service
@Transactional(readOnly = true)
public class RucherServiceImpl implements RucherService {

    private final RucherRepository repository;
    private final RucherMapper mapper;

    public RucherServiceImpl(RucherRepository repository, RucherMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<RucherResponse> lister(UtilisateurCourant utilisateur) {
        List<Rucher> ruchers = utilisateur.admin()
                ? repository.findAll()
                : repository.findByProprietaireEmail(utilisateur.email());
        return ruchers.stream().map(mapper::versResponse).toList();
    }

    @Override
    public RucherResponse trouver(Long id, UtilisateurCourant utilisateur) {
        return mapper.versResponse(chargerAccessible(id, utilisateur));
    }

    @Override
    @Transactional
    public RucherResponse creer(RucherRequest request, UtilisateurCourant utilisateur) {
        Rucher rucher = new Rucher();
        mapper.copier(request, rucher);
        rucher.setProprietaireEmail(utilisateur.email());
        return mapper.versResponse(repository.save(rucher));
    }

    @Override
    @Transactional
    public RucherResponse modifier(Long id, RucherRequest request, UtilisateurCourant utilisateur) {
        Rucher rucher = chargerAccessible(id, utilisateur);
        // Pas de save() : l'entité est suivie par Hibernate, qui écrit les changements au commit.
        mapper.copier(request, rucher);
        return mapper.versResponse(rucher);
    }

    @Override
    @Transactional
    public void supprimer(Long id, UtilisateurCourant utilisateur) {
        repository.delete(chargerAccessible(id, utilisateur));
    }

    /**
     * Le rucher d'un autre utilisateur donne la même erreur 404 qu'un rucher inexistant :
     * répondre 403 révélerait que cet identifiant existe.
     */
    private Rucher chargerAccessible(Long id, UtilisateurCourant utilisateur) {
        return repository.findById(id)
                .filter(r -> utilisateur.peutAcceder(r.getProprietaireEmail()))
                .orElseThrow(() -> new RessourceIntrouvableException("Rucher " + id + " introuvable"));
    }
}
