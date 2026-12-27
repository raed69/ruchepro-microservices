package tn.epi.ruchepro.visite.model;

/**
 * Ruche telle que reçue de rucher-service. Ce n'est pas une entité : elle n'est jamais enregistrée ici.
 * On ne déclare que les champs utiles, les autres champs du JSON sont ignorés.
 */
public record Ruche(Long id, String code, String statut, Long rucherId, String rucherNom) {

    public boolean estActive() {
        return "ACTIVE".equals(statut);
    }
}
