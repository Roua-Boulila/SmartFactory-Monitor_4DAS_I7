# spare-parts-service

Microservice **SmartFactory Monitor** : gestion des pièces de rechange (pièces, stock, mouvements, réservations).

- Port : **8086** — nom Eureka : `spare-parts-service`
- Spring Boot 3.5.16, Java 21, Spring Cloud 2025.0.0
- Base : MySQL/MariaDB `spare_parts_db` (créée automatiquement), utilisateur `root`, mot de passe vide (XAMPP)
- Swagger : http://localhost:8086/swagger-ui/index.html — OpenAPI : http://localhost:8086/v3/api-docs

## Lancer

1. Démarrer MySQL (XAMPP) puis Eureka (`Backend/eureka-server`, port 8761).
2. Lancer `SparePartsServiceApplication` (ou `./mvnw spring-boot:run`).
3. Au premier démarrage, 4 pièces et 1 réservation de démonstration sont insérées (désactivable : `app.demo-data.enabled=false`).
4. Deuxième instance (load balancing) : option VM `-Dserver.port=8096`.

Variables d'environnement facultatives : `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `EUREKA_URL`.

## Endpoints

| Méthode | URL | Réponses |
|---|---|---|
| GET | /api/v1/pieces | 200 |
| GET | /api/v1/pieces/stock-faible | 200 |
| GET | /api/v1/pieces/{id} | 200, 400, 404 |
| POST | /api/v1/pieces | 201 (Location), 400, 409 |
| PUT | /api/v1/pieces/{id} | 200, 400, 404, 409 |
| DELETE | /api/v1/pieces/{id} | 204, 404, 409 |
| GET | /api/v1/mouvements | 200 |
| GET | /api/v1/mouvements/{id} | 200, 404 |
| POST | /api/v1/mouvements | 201 (Location), 400, 404, 409 |
| GET | /api/v1/reservations[?interventionId=] | 200 |
| GET | /api/v1/reservations/{id} | 200, 404 |
| POST | /api/v1/reservations | 201 (Location), 400, 404, 409 |
| PUT | /api/v1/reservations/{id}/annuler | 200, 404, 409 |
| PUT | /api/v1/reservations/{id}/consommer | 200, 404, 409 |

Les erreurs sont au format Problem Details (`application/problem+json` : `title`, `status`, `detail`, et `erreurs` pour une validation 400).

## Contrat pour maintenance-service (OpenFeign)

`POST /api/v1/reservations` (via Eureka : `http://spare-parts-service/api/v1/reservations`)

```json
{ "pieceId": 1, "interventionId": 15, "quantite": 5 }
```

| Code | Cas |
|---|---|
| 201 | Réservation créée (statut RESERVEE) |
| 400 | Champ manquant ou quantité <= 0 |
| 404 | Pièce introuvable |
| 409 | « Stock disponible insuffisant » **ou** « Une réservation active existe déjà pour cette pièce et cette intervention » |

## Règles métier

1. Quantité disponible = quantiteEnStock - quantiteReservee.
2. Réservation : augmente quantiteReservee (le stock physique ne change pas). Consommation : diminue stock physique et réservé, et crée un mouvement SORTIE. Annulation : libère le réservé.
3. Un mouvement est enregistré à chaque modification du stock physique : ENTREE, SORTIE, AJUSTEMENT. Le stock initial d'une pièce crée un mouvement ENTREE « Stock initial ».
4. 409 si la quantité demandée (réservation ou SORTIE manuelle) dépasse le disponible.
5. AJUSTEMENT : sensAjustement obligatoire (AUGMENTATION ou DIMINUTION) ; une DIMINUTION ne peut pas descendre sous la quantité réservée (409). sensAjustement est interdit pour ENTREE et SORTIE (400).
6. Une réservation n'est consommable ou annulable qu'une fois, à l'état RESERVEE (409 sinon).
7. Une seule réservation RESERVEE par couple (pièce, intervention).
8. estEnStockFaible() : disponible <= seuilMinimum.
9. PUT /pieces/{id} ne modifie jamais le stock (seuls les mouvements le font).
10. Concurrence : verrou optimiste (@Version) sur Piece et Reservation, conflit renvoyé en 409.

## Tests

- `./mvnw test` : tests unitaires des règles métier (sans base de données).
- Postman : importer `spare-parts-service.postman_collection.json`, lancer le dossier « Scénario principal » dans l'ordre.
