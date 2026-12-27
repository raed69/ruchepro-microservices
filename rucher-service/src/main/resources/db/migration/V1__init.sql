-- Schéma initial de bd-rucher
CREATE TABLE rucher (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    nom                VARCHAR(100) NOT NULL,
    localisation       VARCHAR(200) NOT NULL,
    -- Simple valeur issue du JWT : les comptes sont dans une autre base (bd-auth),
    -- donc aucune clé étrangère n'est possible.
    proprietaire_email VARCHAR(150) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_rucher_proprietaire (proprietaire_email)
);

CREATE TABLE ruche (
    id                BIGINT      NOT NULL AUTO_INCREMENT,
    code              VARCHAR(30) NOT NULL,
    type_ruche        VARCHAR(50) NOT NULL,
    date_installation DATE        NOT NULL,
    statut            VARCHAR(20) NOT NULL,
    rucher_id         BIGINT      NOT NULL,
    PRIMARY KEY (id),
    -- Le code est unique dans un rucher, mais deux ruchers peuvent avoir chacun une ruche R1.
    CONSTRAINT uk_ruche_rucher_code UNIQUE (rucher_id, code),
    CONSTRAINT fk_ruche_rucher FOREIGN KEY (rucher_id) REFERENCES rucher (id)
);
