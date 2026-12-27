-- Schéma initial de bd-notification
CREATE TABLE notification (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    event_id      VARCHAR(36)  NOT NULL,
    visite_id     BIGINT       NOT NULL,
    destinataire  VARCHAR(150) NOT NULL,
    sujet         VARCHAR(200) NOT NULL,
    message       VARCHAR(1000) NOT NULL,
    statut        VARCHAR(20)  NOT NULL,
    date_creation DATETIME(6)  NOT NULL,
    lue           BOOLEAN      NOT NULL,
    PRIMARY KEY (id),
    -- RabbitMQ peut livrer deux fois le même message : une seule notification par événement.
    CONSTRAINT uk_notification_event UNIQUE (event_id),
    INDEX idx_notification_destinataire (destinataire)
);
