# RuchePro : suivi sanitaire de ruchers

Mini-projet Spring Boot en microservices, Raed Bouguerra, groupe C (5ème GL, EPI Sousse, 2026/2027).

Un apiculteur gère ses ruchers et ses ruches, et enregistre ses visites d'inspection. Si une visite
révèle un problème (colonie malade, reine absente, moins de 5 kg de réserves), il reçoit un email
et une notification.

## Architecture

| Module | Port | Rôle |
|---|---|---|
| `config-service` | 9999 | Configuration centralisée |
| `discovery-service` | 8761 | Annuaire Eureka |
| `gateway-service` | 8888 | Point d'entrée unique, routage dynamique, premier contrôle du JWT |
| `auth-service` | 8081 | Inscription, connexion, génération du JWT |
| `rucher-service` | 8082 | Ruchers et ruches |
| `visite-service` | 8083 | Visites, client Feign, producteur RabbitMQ |
| `notification-service` | 8084 | Consommateur RabbitMQ, emails, notifications |

- **Synchrone** : visite-service vérifie la ruche auprès de rucher-service avec OpenFeign.
- **Asynchrone** : visite-service publie une alerte dans RabbitMQ, notification-service la traite.
- Une base MySQL par service, créée automatiquement et versionnée par Flyway.

Technologies : Java 21, Spring Boot 4.2.0, Spring Cloud 2026.0.0, MySQL 8.4, RabbitMQ, Mailpit.

## Lancement (Windows)

Il faut un JDK 21 et Docker Desktop démarré. Maven n'est pas nécessaire (`mvnw` est inclus).

```powershell
powershell -ExecutionPolicy Bypass -File .\start-all.ps1
```

Le script démarre Docker, compile si besoin, puis lance les services dans l'ordre.
Après une modification du code, arrêter les services et recompiler avec `.\mvnw.cmd clean package`
(`JAVA_HOME` doit désigner le JDK 21).

```powershell
powershell -ExecutionPolicy Bypass -File .\stop-all.ps1    # arrêter les services
docker compose stop                                        # arrêter l'infrastructure
```

Pour changer les mots de passe et le secret JWT, copier `.env.example` en `.env`.
Les valeurs par défaut sont réservées au développement. MySQL ne lit son mot de passe
qu'à la création de son volume : le choisir avant le premier lancement.

| Interface | Adresse |
|---|---|
| Gateway | http://localhost:8888 |
| Eureka | http://localhost:8761 |
| RabbitMQ | http://localhost:15672 (guest / guest) |
| Mailpit | http://localhost:8025 |
| Swagger | http://localhost:8081/swagger-ui.html (et 8082, 8083, 8084) |

## Démonstration

Importer `postman/RuchePro.postman_collection.json` dans Postman et exécuter les dossiers dans l'ordre.
Le jeton et les identifiants sont enregistrés automatiquement.

Pour montrer qu'un message attend quand le consommateur est arrêté :

1. `powershell -ExecutionPolicy Bypass -File .\stop-all.ps1 -Service notification-service`
2. Rejouer la requête « Visite MALADE : alerte » : elle répond 201, et le message attend dans la queue `notification.alertes`.
3. `powershell -ExecutionPolicy Bypass -File .\start-all.ps1 -Service notification-service`
4. L'email arrive dans Mailpit.

## Tests

```powershell
.\mvnw.cmd test
```
