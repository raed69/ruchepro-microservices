package tn.epi.ruchepro.visite.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Compte rendu d'inspection d'une ruche. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Visite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** La ruche est dans la base d'un autre service : on garde son identifiant, pas une relation JPA. */
    @Column(nullable = false)
    private Long rucheId;

    @Column(nullable = false)
    private LocalDate dateVisite;

    // VARCHAR plutôt que le type ENUM de MySQL : ajouter un état ne modifiera pas la table.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private EtatSante etatSante;

    @Column(nullable = false)
    private boolean reinePresente;

    @Column(nullable = false)
    private int reservesKg;

    @Column(length = 1000)
    private String observations;

    /** Auteur de la visite, lu dans le JWT. C'est aussi le destinataire de l'alerte. */
    @Column(nullable = false, updatable = false, length = 150)
    private String apiculteurEmail;
}
