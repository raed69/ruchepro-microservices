package tn.epi.ruchepro.rucher.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.epi.ruchepro.rucher.entity.Ruche;

public interface RucheRepository extends JpaRepository<Ruche, Long> {

    List<Ruche> findByRucherId(Long rucherId);

    boolean existsByRucherIdAndCode(Long rucherId, String code);

    /** Pour la modification : la ruche elle-même ne doit pas compter comme un doublon. */
    boolean existsByRucherIdAndCodeAndIdNot(Long rucherId, String code, Long id);
}
