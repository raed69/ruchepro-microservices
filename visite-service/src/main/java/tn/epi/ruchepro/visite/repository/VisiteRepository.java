package tn.epi.ruchepro.visite.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.epi.ruchepro.visite.entity.Visite;

public interface VisiteRepository extends JpaRepository<Visite, Long> {

    List<Visite> findByRucheId(Long rucheId);

    List<Visite> findByApiculteurEmail(String apiculteurEmail);

    List<Visite> findByApiculteurEmailAndRucheId(String apiculteurEmail, Long rucheId);
}
