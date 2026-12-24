# SmartFactory Monitor — User Service (Keycloak)

Microservice de profils utilisateurs. **Keycloak est l'autorité d'identité** : il gère l'inscription, la connexion, les mots de passe, les sessions, les rôles et émet les JWT. Ce service ne stocke aucun mot de passe et ne fabrique aucun JWT.

## Stack
- Java 21, Spring Boot 3.4.5, Maven
- Spring Security OAuth2 Resource Server (validation JWT par issuer/JWKS Keycloak)
- H2 / Spring Data JPA pour les profils applicatifs
- Eureka, Kafka optionnel, Swagger/OpenAPI

## Configuration Keycloak attendue
- URL locale : `http://localhost:8081`
- Realm : `smartfactory`
- Client Angular public : `smartfactory-angular` (Standard Flow activé, PKCE recommandé)
- Rôles de realm : `ADMIN`, `MANAGER`, `TECHNICIAN`, `USER`
- Le client `user-service` confidentiel avec service account n'est pas requis pour la validation JWT seule. Il ne faut pas exposer son secret dans Angular.
- Les rôles doivent apparaître dans le claim `realm_access.roles` du token (comportement standard des rôles de realm Keycloak).

**Important :** dans Keycloak, crée aussi `MANAGER` et `TECHNICIAN` si tu veux utiliser ces autorisations historiques. Les rôles `ADMIN` et `USER` seuls ne donnent pas automatiquement les droits `MANAGER`.

## Démarrer Keycloak
Si le conteneur Keycloak existe déjà et fonctionne, ne relance pas `docker run`. Sinon :
```powershell
docker run --name keycloak -p 8081:8080 -e KC_BOOTSTRAP_ADMIN_USERNAME=admin -e KC_BOOTSTRAP_ADMIN_PASSWORD=admin quay.io/keycloak/keycloak:26.8.4 start-dev
```
Console : http://localhost:8081

## Démarrer le service
Dans IntelliJ, ouvrir le dossier contenant `pom.xml`, utiliser JDK 21 et recharger Maven.
```powershell
.\mvnw.cmd clean verify
```
Si le projet ne contient pas Maven Wrapper :
```powershell
mvn clean verify
```
Puis lancer `UserServiceApplication`.

Service : http://localhost:8085  
Swagger : http://localhost:8085/swagger-ui.html  
Health : http://localhost:8085/actuator/health  
H2 console : http://localhost:8085/h2-console  
JDBC URL : `jdbc:h2:file:./data/userdb`, user `sa`, mot de passe vide.

La valeur `issuer-uri` doit correspondre exactement à l'URL publique utilisée par le service pour joindre Keycloak. Pour un service exécuté sur l'hôte Windows, `http://localhost:8081/realms/smartfactory` convient. Si User Service tourne dans Docker, `localhost` désigne le conteneur : remplacer l'URL par le nom DNS du service Keycloak sur le réseau Docker.

## API
Toutes les routes métier exigent `Authorization: Bearer <access_token>` sauf Swagger, health et H2 console.
- `GET /api/auth/me` : renvoie les claims d'identité du token courant.
- `POST /api/users/profile` : crée le profil local associé au `sub` Keycloak. Le JSON attend `firstName`, `lastName`, `username`, `email`, `phone`, `role`. Ne pas envoyer de mot de passe.
- `GET /api/users` : ADMIN ou MANAGER.
- `GET /api/users/{id}` : ADMIN ou MANAGER.
- `GET /api/users/username/{username}` : ADMIN ou MANAGER.
- `PUT /api/users/{id}` : ADMIN.
- `DELETE /api/users/{id}` : ADMIN.
- `PATCH /api/users/{id}/status` : ADMIN.

Exemple de profil (après connexion Angular/Keycloak) :
```json
{
  "firstName": "Samira",
  "lastName": "Example",
  "username": "samira",
  "email": "samira@example.com",
  "phone": "+21600000000",
  "role": "USER"
}
```

## Rôles et sécurité
Le convertisseur Spring Security lit `realm_access.roles` et les transforme en autorités `ROLE_<ROLE>`. Les annotations `@PreAuthorize` utilisent donc `hasRole('ADMIN')`, etc. Attribuer les rôles aux utilisateurs dans Keycloak, pas dans l'API de profils. L'état `enabled` de ce profil local n'est pas une désactivation du compte Keycloak : désactiver le compte d'identité dans la console Keycloak.

## Kafka et Eureka
Kafka et Eureka sont conservés mais désactivés par défaut pour permettre le démarrage autonome. Activer avec `KAFKA_ENABLED=true` et configurer le broker. Activer l'enregistrement Eureka avec `EUREKA_REGISTER=true` et configurer `EUREKA_SERVER_URL`.

## Migration depuis l'ancienne version
Les colonnes/mécanismes d'authentification locale (mot de passe BCrypt, JwtService, JwtAuthenticationFilter, endpoints login/register locaux) ont été retirés. Les anciens comptes H2 ne deviennent pas automatiquement des comptes Keycloak. Créer les utilisateurs dans Keycloak puis créer leur profil via `POST /api/users/profile`.
