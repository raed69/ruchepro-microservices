package tn.epi.ruchepro.rucher.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.epi.ruchepro.rucher.entity.Rucher;

public interface RucherRepository extends JpaRepository<Rucher, Long> {

    List<Rucher> findByProprietaireEmail(String proprietaireEmail);
}
