-- Schéma initial de bd-auth
CREATE TABLE utilisateur (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    nom          VARCHAR(100) NOT NULL,
    email        VARCHAR(150) NOT NULL,
    -- Hash BCrypt (60 caractères), jamais le mot de passe en clair
    mot_de_passe VARCHAR(100) NOT NULL,
    role         VARCHAR(20)  NOT NULL,
    PRIMARY KEY (id),
    -- Dernier rempart si deux inscriptions identiques arrivent en même temps
    CONSTRAINT uk_utilisateur_email UNIQUE (email)
);
