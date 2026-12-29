# Lancement local (sans Docker)

Prérequis : JDK 21, XAMPP (MySQL), PostgreSQL, MongoDB (pour analytics), Keycloak 24.0.4 dans `C:\keycloak-24.0.4`, Kafka 3.7.0 dans `C:\kafka`.

1. Démarrer MySQL, PostgreSQL et MongoDB, puis `demarrer-infra.bat`.
2. Lancer dans IntelliJ : eureka-server, api-gateway, spare-parts, machine, user, maintenance, alert, event, analytics.
3. machine-service : variable `DB_PASSWORD` = mot de passe PostgreSQL.

| Service | Port |
|---|---|
| Eureka | 8761 |
| Gateway (Swagger : /swagger-ui.html) | 8095 |
| alert | 8081 |
| machine | 8082 |
| analytics | 8084 |
| maintenance | 8085 |
| spare-parts | 8086 |
| user | 8087 |
| event | 8093 |
| Keycloak | 8180 |

Test de la chaîne (jeton `admin`) : `POST http://localhost:8095/event-service/api/simulator/trigger/high-temperature/1`
(event-service avec `SIMULATOR_ENABLED=true` ; règle d'alerte TEMPERATURE > 80 créée au préalable).
