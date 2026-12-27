package tn.epi.ruchepro.visite.mapper;

import org.springframework.stereotype.Component;

import tn.epi.ruchepro.visite.dto.VisiteRequest;
import tn.epi.ruchepro.visite.dto.VisiteResponse;
import tn.epi.ruchepro.visite.entity.Visite;

@Component
public class VisiteMapper {

    public Visite versEntite(VisiteRequest request) {
        Visite v = new Visite();
        v.setRucheId(request.rucheId());
        v.setDateVisite(request.dateVisite());
        v.setEtatSante(request.etatSante());
        v.setReinePresente(request.reinePresente());
        v.setReservesKg(request.reservesKg());
        v.setObservations(request.observations());
        return v;
    }

    public VisiteResponse versResponse(Visite v) {
        return new VisiteResponse(v.getId(), v.getRucheId(), v.getDateVisite(), v.getEtatSante(),
                v.isReinePresente(), v.getReservesKg(), v.getObservations(), v.getApiculteurEmail());
    }
}
