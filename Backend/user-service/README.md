# SmartFactory Monitor — User Service

Microservice Spring Boot autonome pour la gestion des comptes et des rôles du projet SmartFactory Monitor.

## Stack
- Java 21, Spring Boot 3.4.5, Maven
- Spring Web, Spring Data JPA, Spring Security, Bean Validation
- H2 (conforme à la répartition du dépôt : user-service / H2)
- JWT (Bearer), BCrypt
- Spring Cloud Netflix Eureka Client (enregistrement/découverte du service)
- Spring Kafka (publication optionnelle des événements utilisateur)
- Swagger / OpenAPI

## Importer et démarrer dans IntelliJ IDEA
1. Décompresser `user-service.zip`.
2. IntelliJ IDEA → **Open** → sélectionner le dossier `user-service` (celui qui contient `pom.xml`).
3. Configurer un JDK 21 (File → Project Structure → SDK).
4. Laisser IntelliJ importer le projet Maven.
5. Lancer `UserServiceApplication`.

Ou depuis un terminal dans le dossier :
```bash
mvn spring-boot:run
```

Service : `http://localhost:8081`  
Swagger : `http://localhost:8081/swagger-ui.html`  
Health : `http://localhost:8081/actuator/health`  
Console H2 : `http://localhost:8081/h2-console` (JDBC URL par défaut `jdbc:h2:file:./data/userdb`, user `sa`, mot de passe vide).

> Le client Eureka cible par défaut `http://localhost:8761/eureka/` (serveur attendu dans la stack Infrastructure ; ajuster `EUREKA_SERVER_URL` si besoin).

La clé JWT par défaut est réservée au développement local. Définir `JWT_SECRET` avec une valeur aléatoire d'au moins 32 caractères avant tout déploiement.

## Contrat REST (diapositive User Service du dossier de présentation)
| Méthode | Endpoint | Accès |
|---|---|---|
| POST | `/api/auth/register` | Public ; le rôle initial est TECHNICIAN |
| POST | `/api/auth/login` | Public |
| POST | `/api/auth/refresh` | Utilisateur authentifié |
| GET | `/api/users` | ADMIN, MANAGER |
| GET | `/api/users/{id}` | ADMIN, MANAGER |
| PUT | `/api/users/{id}` | ADMIN |
| DELETE | `/api/users/{id}` | ADMIN |
| PATCH | `/api/users/{id}/status` | ADMIN |

Les rôles sont `ADMIN`, `MANAGER`, `TECHNICIAN`. Les mots de passe ne sont jamais renvoyés dans les réponses et sont stockés avec BCrypt.

### Exemple d'inscription
```http
POST /api/auth/register
Content-Type: application/json

{
  "firstName": "Farah",
  "lastName": "Amor",
  "username": "farah",
  "email": "farah@example.com",
  "password": "ChangeMe123!",
  "phone": "+21600000000"
}
```
L'inscription publique crée un compte `TECHNICIAN`. Pour des raisons de sécurité, elle ne permet pas de s'auto-attribuer ADMIN ou MANAGER. Créer le premier administrateur par une opération contrôlée en base ou par un mécanisme d'initialisation protégé avant mise en service.

### Connexion
```http
POST /api/auth/login
Content-Type: application/json

{"username":"farah","password":"ChangeMe123!"}
```
Puis envoyer `Authorization: Bearer <accessToken>` pour les routes protégées.

### Désactiver un compte
```http
PATCH /api/users/1/status
Authorization: Bearer <ADMIN_TOKEN>
Content-Type: application/json

{"enabled":false}
```

## Kafka (facultatif)
Par défaut `KAFKA_ENABLED=false`, donc le service démarre sans broker Kafka. Pour publier les événements de cycle de vie utilisateur, démarrer Kafka puis définir :
```bash
KAFKA_ENABLED=true
KAFKA_BOOTSTRAP_SERVERS=localhost:9092
KAFKA_USER_TOPIC=user-events
```
Événements publiés : `USER_CREATED`, `USER_UPDATED`, `USER_ACTIVATED`, `USER_DEACTIVATED`, `USER_DELETED`. Le payload contient l'identifiant utilisateur, username, email, rôle et état (jamais le mot de passe).

## Docker
```bash
docker build -t smartfactory-user-service .
docker run --rm -p 8081:8081 -e JWT_SECRET='replace-with-a-long-random-secret-value' smartfactory-user-service
```

## Limites d'intégration à confirmer avec l'équipe
Le dépôt GitHub public confirme Java 21 / Spring Boot, H2 pour `user-service`, Keycloak dans la stack d'infrastructure et un API Gateway/Eureka/Config Server. La copie du dépôt n'a pas pu être récupérée dans cet environnement ; le présent projet est donc construit à partir du README public et du contrat des diapositives 11–15, sans prétendre reproduire à l'identique les conventions internes non visibles des autres dossiers. Cette version embarque une authentification JWT autonome pour pouvoir être lancée et testée seule. Si l'équipe impose Keycloak comme autorité d'identité, il faudra remplacer le login/JWT local par l'intégration OAuth2 Resource Server/Keycloak et harmoniser le format des rôles avec le Gateway.
