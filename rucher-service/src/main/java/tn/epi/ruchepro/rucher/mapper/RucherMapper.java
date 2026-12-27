package tn.epi.ruchepro.rucher.mapper;

import org.springframework.stereotype.Component;

import tn.epi.ruchepro.rucher.dto.RucherRequest;
import tn.epi.ruchepro.rucher.dto.RucherResponse;
import tn.epi.ruchepro.rucher.entity.Rucher;

@Component
public class RucherMapper {

    public RucherResponse versResponse(Rucher r) {
        return new RucherResponse(r.getId(), r.getNom(), r.getLocalisation(), r.getProprietaireEmail());
    }

    /** Sert à la création et à la modification. Le propriétaire est géré par le service. */
    public void copier(RucherRequest request, Rucher rucher) {
        rucher.setNom(request.nom().trim());
        rucher.setLocalisation(request.localisation().trim());
    }
}
