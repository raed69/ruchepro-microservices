package tn.epi.ruchepro.rucher.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Ruche {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String code;

    @Column(nullable = false, length = 50)
    private String typeRuche;

    @Column(nullable = false)
    private LocalDate dateInstallation;

    // VARCHAR plutôt que le type ENUM de MySQL : ajouter un statut ne modifiera pas la table.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private StatutRuche statut;

    // LAZY : le rucher n'est chargé que si on en a besoin (EAGER par défaut pour @ManyToOne).
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rucher_id", nullable = false, updatable = false)
    private Rucher rucher;
}
