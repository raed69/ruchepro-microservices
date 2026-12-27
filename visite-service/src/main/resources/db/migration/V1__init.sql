-- Schéma initial de bd-visite
CREATE TABLE visite (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    -- Identifiant d'une ruche de bd-rucher : référence distante, donc sans clé étrangère.
    -- Son existence est vérifiée par un appel synchrone à rucher-service.
    ruche_id         BIGINT       NOT NULL,
    date_visite      DATE         NOT NULL,
    etat_sante       VARCHAR(20)  NOT NULL,
    reine_presente   BOOLEAN      NOT NULL,
    reserves_kg      INT          NOT NULL,
    observations     VARCHAR(1000),
    apiculteur_email VARCHAR(150) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_visite_apiculteur (apiculteur_email),
    INDEX idx_visite_ruche (ruche_id)
);
