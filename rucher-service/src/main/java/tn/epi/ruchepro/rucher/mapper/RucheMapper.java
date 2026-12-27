package tn.epi.ruchepro.rucher.mapper;

import org.springframework.stereotype.Component;

import tn.epi.ruchepro.rucher.dto.RucheRequest;
import tn.epi.ruchepro.rucher.dto.RucheResponse;
import tn.epi.ruchepro.rucher.entity.Ruche;

@Component
public class RucheMapper {

    public RucheResponse versResponse(Ruche r) {
        return new RucheResponse(r.getId(), r.getCode(), r.getTypeRuche(), r.getDateInstallation(),
                r.getStatut(), r.getRucher().getId(), r.getRucher().getNom());
    }

    public void copier(RucheRequest request, Ruche ruche) {
        ruche.setCode(request.code().trim());
        ruche.setTypeRuche(request.typeRuche().trim());
        ruche.setDateInstallation(request.dateInstallation());
        ruche.setStatut(request.statut());
    }
}
