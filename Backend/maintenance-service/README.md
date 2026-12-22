# Maintenance Service - SmartFactory Monitor

Planification des interventions de maintenance, affectation des techniciens et suivi jusqu'a la cloture.
Spring Boot 3.5 - MySQL (`maintenance_db`) - Kafka - OpenFeign - Eureka - Keycloak (JWT) - Swagger.

## Demarrer en local (sans les autres services)

Prerequis : JDK 17 ou plus, MySQL (ou XAMPP) sur `localhost:3306`. Maven n'est pas necessaire : utilisez celui d'IntelliJ.

1. Dans IntelliJ : **File > Open** sur le `pom.xml`, puis *Open as Project*.
2. Creer une configuration Maven avec la commande :
   `spring-boot:run -Dspring-boot.run.profiles=dev`
   (le profil `dev` desactive Keycloak et les appels aux autres services ; un avertissement
   "Config Server" au demarrage est normal).
3. Ouvrir **http://localhost:8085/swagger-ui.html** et choisir **Direct (8085)** dans la liste *Servers*.

Variables utiles : `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` (defaut : root sans mot de passe), `SERVER_PORT` (defaut 8085),
`KAFKA_BOOTSTRAP_SERVERS` (defaut localhost:9092). Sans broker Kafka l'application demarre quand meme (avertissements dans les logs).
Hors profil `dev`, sans broker, le demarrage est nettement plus long (tentative de creation des topics).

Si MySQL est en realite MariaDB (XAMPP), un avertissement Hibernate sur la version est normal.

### Avec Docker (MySQL + Kafka + service)

    docker compose up --build

## Essayer l'API (profil dev)

    # planifier une intervention
    curl -i -X POST http://localhost:8085/api/interventions -H "Content-Type: application/json" \
      -d '{"idMachine":1,"titre":"Remplacer le roulement","type":"CORRECTIVE","priorite":"ELEVEE"}'

    # affecter, demarrer, terminer
    curl -X PATCH http://localhost:8085/api/interventions/1/assign -H "Content-Type: application/json" -d '{"idTechnicien":7}'
    curl -X PATCH http://localhost:8085/api/interventions/1/start
    curl -X PATCH http://localhost:8085/api/interventions/1/complete -H "Content-Type: application/json" \
      -d '{"resume":"Roulement remplace","actionsRealisees":"Remontage","dureeMinutes":45}'

    # mes interventions (en dev, l'identifiant vient de l'en-tete X-User-Id)
    curl http://localhost:8085/api/interventions/me -H "X-User-Id: 7"

Les erreurs sont au format Problem Details (`application/problem+json`) : 400 (validation, avec le champ `errors`),
404, 409 (transition interdite), 403, 503 (service distant indisponible).

## Endpoints

Roles exiges hors profil `dev` (Keycloak). Un technicien n'agit que sur les interventions qui lui sont affectees.

| Methode | Chemin | Description | Roles |
|---|---|---|---|
| POST | `/api/interventions` | Planifier une intervention | MANAGER |
| GET | `/api/interventions` | Lister (`status`, `machineId`, `technicianId`, `page`, `size`) | ADMIN, MANAGER |
| GET | `/api/interventions/me` | Mes interventions | TECHNICIAN |
| GET | `/api/interventions/stats` | Statistiques (`machineId` facultatif) | ADMIN, MANAGER |
| GET | `/api/interventions/{id}` | Consulter | ADMIN, MANAGER, TECHNICIAN |
| PUT | `/api/interventions/{id}` | Modifier | MANAGER |
| PATCH | `/api/interventions/{id}/assign` | Affecter un technicien | MANAGER |
| PATCH | `/api/interventions/{id}/start` | Demarrer | TECHNICIAN |
| PATCH | `/api/interventions/{id}/complete` | Terminer avec un rapport | TECHNICIAN |
| PATCH | `/api/interventions/{id}/cancel` | Annuler | MANAGER |
| POST | `/api/interventions/{id}/reservation` | Relancer la reservation des pieces | MANAGER, TECHNICIAN |

La liste est paginee : `page` commence a 0, `size` vaut 20 par defaut (100 au maximum) et le nombre total est dans
l'en-tete `X-Total-Count`.

## Eureka et Config Server

- **Config Server** : copier `config-repo/maintenance-service.yml` dans le depot de configuration de l'equipe.
  Le service le lit au demarrage (`CONFIG_SERVER_URL`, defaut `http://localhost:8888`). S'il est absent, les valeurs
  de `application.yml` sont utilisees.
- **Eureka** : le service s'inscrit sous le nom `maintenance-service` (`EUREKA_URL`, defaut
  `http://localhost:8761/eureka`). Le profil `dev` s'inscrit aussi ; sans Eureka, de simples
  avertissements s'affichent (`EUREKA_ENABLED_DEV=false` pour les couper).
- **API Gateway** : `http://localhost:8080/maintenance-service/api/interventions`.
- **Swagger global** : `http://localhost:8080/swagger-ui.html`, puis choisir `maintenance-service` en haut a droite.

Ordre de demarrage : MySQL, `eureka-server`, `api-gateway`, puis les microservices.

## Kafka

| Topic | Sens | Contenu |
|---|---|---|
| `alert.created` | consomme | `{"alertId":12,"machineId":1,"severity":"CRITICAL","message":"..."}` (`id` accepte a la place de `alertId`) |
| `intervention.closed` | publie | `{"eventId","interventionId","machineId","alertId","technicianId","completedAt"}` |

Les noms des topics sont configurables (`TOPIC_ALERT_CREATED`, `TOPIC_INTERVENTION_CLOSED`).
Gravite minimale pour creer une intervention automatiquement : `ALERT_MIN_SEVERITY` (defaut `HIGH`).

Tester la reception d'une alerte (avec le docker compose) :

    docker compose exec kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server kafka:9092 --topic alert.created
    > {"alertId":12,"machineId":1,"severity":"CRITICAL","message":"Temperature depassee"}

## Securite (Keycloak)

Hors profil `dev`, le service valide le JWT (`KEYCLOAK_ISSUER_URI`) et lit les roles dans `realm_access.roles`
(ADMIN, MANAGER, TECHNICIAN). Les droits par endpoint sont dans `SecurityConfig`.
`GET /api/interventions/me` et les controles "technicien = proprietaire" ont besoin de l'identifiant numerique de
l'utilisateur dans le jeton : configurez un *mapper* Keycloak qui ajoute le claim `user_id` (ou changez `USER_ID_CLAIM`).

## Contrats a valider avec l'equipe

- **Machine Service** : `GET /api/machines/{id}` (404 si inconnue).
- **User Service** : `GET /api/users/{id}` avec `role` et `enabled` dans la reponse.
- **Spare Parts Service** (aligne sur le code de l'equipe) : `POST /api/v1/reservations` avec
  `{"pieceId":3,"interventionId":1,"quantite":2}`, une requete par piece ; 409 si stock insuffisant, 404 si piece
  inconnue. `GET /api/v1/reservations?interventionId=` et `PUT /api/v1/reservations/{id}/annuler` pour la liberation.
- **Alert Service** : champs du message `alert.created`.
- **Machine / Alert / Analytics** : consomment `intervention.closed`.

## Limites connues

- La reservation de pieces est appelee pendant la transaction. A l'annulation, les pieces sont liberees ; si le
  Spare Parts Service est injoignable, l'annulation est refusee (503) et peut etre relancee.
- Les reservations ne sont pas encore marquees "consommees" (`PUT /api/v1/reservations/{id}/consommer`) a la cloture.
- Publication Kafka apres commit, sans "outbox" : si Kafka est coupe a ce moment, l'evenement est perdu (loggue).
- Pas de circuit breaker : uniquement des timeouts (2 s connexion, 5 s lecture) et la traduction en 503.

## Tests

    mvn test

Tests unitaires : transitions du domaine, service (Mockito) et couche web (MockMvc). Ils n'ont besoin ni de MySQL ni de Kafka.
