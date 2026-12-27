package tn.epi.ruchepro.rucher.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Emplacement qui regroupe des ruches et appartient à un seul apiculteur. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Rucher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 200)
    private String localisation;

    /** Email lu dans le JWT à la création. Il sert à vérifier qui a accès au rucher. */
    @Column(nullable = false, updatable = false, length = 150)
    private String proprietaireEmail;

    // Une ruche n'existe pas sans son rucher : supprimer le rucher supprime ses ruches.
    @OneToMany(mappedBy = "rucher", cascade = CascadeType.REMOVE)
    private List<Ruche> ruches = new ArrayList<>();
}
