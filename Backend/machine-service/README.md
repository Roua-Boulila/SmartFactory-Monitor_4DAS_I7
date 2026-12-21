# Machine Service - SmartFactory Monitor

## Description

Microservice de gestion des machines pour le projet SmartFactory Monitor. Ce service permet de créer, consulter, modifier et supprimer des machines dans le système.

## Technologies utilisées

- **Java 17**
- **Spring Boot 3.2.5**
- **Spring Cloud 2023.0.1**
- **Spring Data JPA**
- **PostgreSQL**
- **Netflix Eureka Client**
- **SpringDoc OpenAPI (Swagger)**
- **Lombok**
- **Maven**

## Prérequis

- Java 17 ou supérieur
- Maven 3.6+
- PostgreSQL 12+
- Eureka Server en cours d'exécution (port 8761)

## Configuration

### Variables d'environnement

Le service utilise les variables d'environnement suivantes (avec valeurs par défaut) :

| Variable | Défaut | Description |
|----------|--------|-------------|
| `SERVER_PORT` | 8082 | Port du microservice |
| `DB_HOST` | localhost | Hôte PostgreSQL |
| `DB_PORT` | 5432 | Port PostgreSQL |
| `DB_NAME` | smartfactory_machine | Nom de la base de données |
| `DB_USERNAME` | postgres | Utilisateur PostgreSQL |
| `DB_PASSWORD` | postgres | Mot de passe PostgreSQL |
| `EUREKA_SERVER_URL` | http://localhost:8761/eureka/ | URL du serveur Eureka |

### Base de données

Créer la base de données PostgreSQL :

```sql
CREATE DATABASE smartfactory_machine;
```

Les tables seront créées automatiquement au démarrage grâce à Hibernate (ddl-auto: update).

## Démarrage

### En local avec Maven

```bash
cd machine-service
mvn clean install
mvn spring-boot:run
```

### Avec un profil spécifique

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

### Avec Docker

```bash
docker build -t machine-service:1.0.0 .
docker run -p 8082:8082 \
  -e DB_HOST=host.docker.internal \
  -e EUREKA_SERVER_URL=http://host.docker.internal:8761/eureka/ \
  machine-service:1.0.0
```

## Endpoints API

### Base URL
- **Accès direct** : `http://localhost:8082/api/machines`
- **Via API Gateway** : `http://localhost:8080/api/machines`

### Opérations CRUD

| Méthode | Endpoint | Description | Corps de requête |
|---------|----------|-------------|------------------|
| POST | `/api/machines` | Créer une machine | MachineRequestDTO |
| GET | `/api/machines` | Lister toutes les machines | - |
| GET | `/api/machines/{id}` | Consulter une machine | - |
| PUT | `/api/machines/{id}` | Modifier une machine | MachineRequestDTO |
| DELETE | `/api/machines/{id}` | Supprimer une machine | - |

### Modèle de données

#### MachineRequestDTO (Création/Modification)

```json
{
  "name": "Machine A",
  "reference": "MACH-001",
  "description": "Machine de production ligne 1",
  "location": "Atelier A - Zone 1",
  "status": "RUNNING"
}
```

**Statuts disponibles** : `RUNNING`, `STOPPED`, `MAINTENANCE`

#### MachineResponseDTO (Réponse)

```json
{
  "id": 1,
  "name": "Machine A",
  "reference": "MACH-001",
  "description": "Machine de production ligne 1",
  "location": "Atelier A - Zone 1",
  "status": "RUNNING"
}
```

## Documentation Swagger

Une fois le service démarré, accédez à la documentation interactive :

- **Swagger UI** : http://localhost:8082/swagger-ui.html
- **OpenAPI JSON** : http://localhost:8082/api-docs

## Codes de réponse HTTP

| Code | Signification |
|------|---------------|
| 200 | Opération réussie |
| 201 | Machine créée |
| 204 | Machine supprimée |
| 400 | Données invalides |
| 404 | Machine introuvable |
| 409 | Référence déjà utilisée |
| 500 | Erreur serveur |

## Tests avec Postman

### 1. Créer une machine

**POST** `http://localhost:8082/api/machines`

```json
{
  "name": "Machine de découpe laser",
  "reference": "LASER-001",
  "description": "Machine de découpe laser haute précision",
  "location": "Atelier B - Zone 2",
  "status": "RUNNING"
}
```

### 2. Lister toutes les machines

**GET** `http://localhost:8082/api/machines`

### 3. Consulter une machine

**GET** `http://localhost:8082/api/machines/1`

### 4. Modifier une machine

**PUT** `http://localhost:8082/api/machines/1`

```json
{
  "name": "Machine de découpe laser",
  "reference": "LASER-001",
  "description": "Machine de découpe laser haute précision - Mise à jour 2024",
  "location": "Atelier B - Zone 3",
  "status": "MAINTENANCE"
}
```

### 5. Supprimer une machine

**DELETE** `http://localhost:8082/api/machines/1`

## Enregistrement Eureka

Le service s'enregistre automatiquement auprès d'Eureka sous le nom **MACHINE-SERVICE**.

Vérification : http://localhost:8761

## Intégration avec API Gateway

### Configuration requise dans le Gateway

Le Spring Cloud Gateway doit contenir la configuration suivante dans `application.yml` :

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: machine-service
          uri: lb://MACHINE-SERVICE
          predicates:
            - Path=/api/machines/**
```

Cela permet d'accéder au service via : `http://localhost:8080/api/machines`

## Structure du projet

```
machine-service/
├── src/
│   ├── main/
│   │   ├── java/com/smartfactory/machine/
│   │   │   ├── MachineServiceApplication.java
│   │   │   ├── config/
│   │   │   │   └── OpenApiConfig.java
│   │   │   ├── controller/
│   │   │   │   └── MachineController.java
│   │   │   ├── dto/
│   │   │   │   ├── MachineRequestDTO.java
│   │   │   │   └── MachineResponseDTO.java
│   │   │   ├── entity/
│   │   │   │   ├── Machine.java
│   │   │   │   └── MachineStatus.java
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── MachineNotFoundException.java
│   │   │   │   └── DuplicateReferenceException.java
│   │   │   ├── repository/
│   │   │   │   └── MachineRepository.java
│   │   │   └── service/
│   │   │       ├── MachineService.java
│   │   │       └── MachineServiceImpl.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── application-local.yml
│   └── test/
├── pom.xml
├── Dockerfile
└── README.md
```

## Logs

Les logs sont configurés avec les niveaux suivants :
- **INFO** : pour l'application générale
- **DEBUG** : pour les requêtes SQL (en profil local)

## Auteur

Projet académique - Architecture Web Distribuée

## Licence

Projet académique - Tous droits réservés
