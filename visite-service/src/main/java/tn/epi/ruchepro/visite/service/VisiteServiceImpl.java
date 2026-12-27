package tn.epi.ruchepro.visite.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.epi.ruchepro.visite.clients.RucheRestClient;
import tn.epi.ruchepro.visite.dto.VisiteDetailResponse;
import tn.epi.ruchepro.visite.dto.VisiteRequest;
import tn.epi.ruchepro.visite.dto.VisiteResponse;
import tn.epi.ruchepro.visite.entity.Visite;
import tn.epi.ruchepro.visite.event.AlerteVisiteEvent;
import tn.epi.ruchepro.visite.exception.RessourceIntrouvableException;
import tn.epi.ruchepro.visite.exception.RucheInactiveException;
import tn.epi.ruchepro.visite.exception.ServiceDistantIndisponibleException;
import tn.epi.ruchepro.visite.mapper.VisiteMapper;
import tn.epi.ruchepro.visite.model.Ruche;
import tn.epi.ruchepro.visite.repository.VisiteRepository;

@Service
@Transactional(readOnly = true)
public class VisiteServiceImpl implements VisiteService {

    private static final Logger log = LoggerFactory.getLogger(VisiteServiceImpl.class);

    private final VisiteRepository repository;
    private final VisiteMapper mapper;
    private final RucheRestClient rucheRestClient;
    private final RegleAlerte regleAlerte;
    private final ApplicationEventPublisher eventPublisher;

    public VisiteServiceImpl(VisiteRepository repository, VisiteMapper mapper, RucheRestClient rucheRestClient,
                             RegleAlerte regleAlerte, ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.mapper = mapper;
        this.rucheRestClient = rucheRestClient;
        this.regleAlerte = regleAlerte;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public List<VisiteResponse> lister(Long rucheId, UtilisateurCourant utilisateur) {
        List<Visite> visites;
        if (utilisateur.admin()) {
            visites = rucheId == null ? repository.findAll() : repository.findByRucheId(rucheId);
        } else {
            visites = rucheId == null
                    ? repository.findByApiculteurEmail(utilisateur.email())
                    : repository.findByApiculteurEmailAndRucheId(utilisateur.email(), rucheId);
        }
        return visites.stream().map(mapper::versResponse).toList();
    }

    @Override
    public VisiteDetailResponse trouver(Long id, UtilisateurCourant utilisateur) {
        Visite visite = repository.findById(id)
                .filter(v -> utilisateur.peutAcceder(v.getApiculteurEmail()))
                .orElseThrow(() -> new RessourceIntrouvableException("Visite " + id + " introuvable"));
        return new VisiteDetailResponse(mapper.versResponse(visite), chercherRucheSiPossible(visite.getRucheId()));
    }

    @Override
    @Transactional
    public VisiteResponse creer(VisiteRequest request, UtilisateurCourant utilisateur) {
        // Appel synchrone : sans la réponse de rucher-service, on ne peut pas décider.
        Ruche ruche = chargerRuche(request.rucheId());
        if (!ruche.estActive()) {
            throw new RucheInactiveException(ruche.code());
        }

        Visite visite = mapper.versEntite(request);
        visite.setApiculteurEmail(utilisateur.email());
        repository.save(visite);

        // Événement interne à Spring : AlerteVisiteProducer l'enverra à RabbitMQ après le commit.
        regleAlerte.motif(visite).ifPresent(motif -> eventPublisher.publishEvent(
                new AlerteVisiteEvent(UUID.randomUUID(), visite.getId(), ruche.id(), ruche.code(),
                        visite.getApiculteurEmail(), motif, Instant.now())));
        return mapper.versResponse(visite);
    }

    /** Création : la ruche est indispensable, donc toute panne de rucher-service donne une erreur 503. */
    private Ruche chargerRuche(Long rucheId) {
        try {
            return rucheRestClient.trouverRuche(rucheId);
        } catch (FeignException.NotFound e) {
            throw new RessourceIntrouvableException("Ruche " + rucheId + " introuvable");
        } catch (FeignException e) {
            log.warn("Appel à rucher-service en échec : {}", e.getMessage());
            throw new ServiceDistantIndisponibleException("rucher-service");
        }
    }

    /** Consultation : la ruche est un complément, on renvoie quand même la visite si elle manque. */
    private Ruche chercherRucheSiPossible(Long rucheId) {
        try {
            return rucheRestClient.trouverRuche(rucheId);
        } catch (FeignException e) {
            log.warn("Ruche {} non récupérée : {}", rucheId, e.getMessage());
            return null;
        }
    }
}
