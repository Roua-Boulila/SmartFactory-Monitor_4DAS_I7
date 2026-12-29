# Analytics Service

Microservice de statistiques et d'analyse pour SmartFactory Monitor.

## 📊 Description

Analytics Service centralise toutes les métriques et indicateurs du système SmartFactory Monitor. Il consomme les événements Kafka publiés par les autres microservices et maintient des statistiques agrégées en temps réel.

## 🎯 Fonctionnalités

### Statistiques Collectées

1. **Machines**
   - Nombre total de machines
   - Répartition par statut (RUNNING, STOPPED, MAINTENANCE)

2. **Événements**
   - Nombre total d'événements de télémétrie
   - Répartition par type (TEMPERATURE, VIBRATION, PRESSURE)
   - Répartition par machine

3. **Alertes**
   - Nombre total d'alertes
   - Alertes actives, acquittées, résolues
   - Répartition par sévérité (LOW, MEDIUM, HIGH, CRITICAL)
   - Répartition par type de métrique
   - Répartition par machine

4. **Pièces de Rechange**
   - Nombre total de pièces
   - Pièces en stock faible
   - Pièces en rupture de stock
   - Nombre de mouvements de stock
   - Réservations actives

## 🔌 Architecture

### Technologies
- **Spring Boot 3.2.5**
- **MongoDB** : stockage des statistiques
- **Apache Kafka** : consommation des événements
- **OpenFeign** : communications REST avec autres services
- **Eureka Client** : découverte de services

### Port
- **8084**

### Base de Données
- **MongoDB** : `analytics_db` (localhost:27017)

## 📡 Topics Kafka Consommés

| Topic | Producteur | Description |
|-------|-----------|-------------|
| `machine.events` | machine-service | Événements machines (créé, modifié, supprimé, changement statut) |
| `telemetry.received` | event-service | Mesures des capteurs |
| `alert.created` | alert-service | Nouvelles alertes créées |
| `alert.events` | alert-service | Changements de statut d'alertes |
| `spare-parts.events` | spare-parts-service | Événements de stock |

## 🌐 API REST

### Endpoints Principaux

```
GET /api/analytics/dashboard
→ Dashboard global avec toutes les statistiques

GET /api/analytics/machines
→ Statistiques des machines

GET /api/analytics/events
→ Statistiques des événements de télémétrie

GET /api/analytics/alerts
→ Statistiques des alertes

GET /api/analytics/spare-parts
→ Statistiques des pièces de rechange
```

### Swagger UI
Accès à la documentation Swagger : `http://localhost:8084/swagger-ui.html`

## 🚀 Démarrage

### Prérequis

1. **Java 17** installé
2. **MongoDB** démarré sur `localhost:27017`
3. **Kafka** démarré sur `localhost:9092`
4. **Eureka Server** démarré sur `localhost:8761`

### Installation MongoDB

#### Windows (via Chocolatey)
```bash
choco install mongodb
mongod --dbpath="C:\data\db"
```

#### Linux/Mac
```bash
brew install mongodb-community
brew services start mongodb-community
```

### Installation Kafka

#### Windows
```bash
# Télécharger Kafka depuis https://kafka.apache.org/downloads
# Extraire dans C:\kafka

# Démarrer Kafka (mode KRaft, sans ZooKeeper)
cd C:\kafka
.\bin\windows\kafka-storage.bat random-uuid
# Copier l'UUID généré
.\bin\windows\kafka-storage.bat format -t <UUID> -c .\config\kraft\server.properties
.\bin\windows\kafka-server-start.bat .\config\kraft\server.properties
```

#### Linux/Mac
```bash
brew install kafka
brew services start kafka
```

### Lancement du Service

```bash
cd Backend/analytics-service
mvn clean install
mvn spring-boot:run
```

Ou depuis IntelliJ IDEA :
1. Ouvrir le projet
2. Exécuter `AnalyticsServiceApplication.java`

### Vérification

```bash
# Health check
curl http://localhost:8084/actuator/health

# Dashboard
curl http://localhost:8084/api/analytics/dashboard
```

## 📦 Structure du Projet

```
analytics-service/
├── src/main/java/com/smartfactory/analytics/
│   ├── config/              # Configuration (Kafka, OpenAPI)
│   ├── controller/          # Controllers REST
│   ├── document/            # Documents MongoDB
│   ├── dto/
│   │   ├── kafka/          # DTOs événements Kafka
│   │   └── response/       # DTOs réponses API
│   ├── exception/          # Gestion des exceptions
│   ├── kafka/              # Consommateurs Kafka
│   ├── repository/         # Repositories MongoDB
│   └── service/            # Logique métier
└── src/main/resources/
    └── application.properties
```

## ⚙️ Configuration

### Variables d'Environnement

| Variable | Défaut | Description |
|----------|--------|-------------|
| `MONGODB_HOST` | localhost | Hôte MongoDB |
| `MONGODB_PORT` | 27017 | Port MongoDB |
| `MONGODB_DATABASE` | analytics_db | Nom de la base |
| `KAFKA_BOOTSTRAP_SERVERS` | localhost:9092 | Serveurs Kafka |
| `EUREKA_URL` | http://localhost:8761/eureka | URL Eureka |

### application.properties

Toutes les configurations sont externalisables via variables d'environnement pour faciliter le déploiement Docker.

## 🔄 Idempotence

Le service gère l'idempotence pour éviter de compter plusieurs fois le même événement :
- **Events** : cache des `eventId` déjà traités
- **Alerts** : cache des `alertId` déjà traités

## 📊 Modèle de Données MongoDB

### Collections

1. **machine_stats** : statistiques machines (document unique "global")
2. **event_stats** : statistiques événements (document unique "global")
3. **alert_stats** : statistiques alertes (document unique "global")
4. **spare_part_stats** : statistiques pièces (document unique "global")

Les statistiques sont stockées dans des documents uniques et mises à jour en temps réel à chaque événement Kafka reçu.

## 🧪 Tests

```bash
# Tests unitaires
mvn test

# Tests d'intégration
mvn verify
```

## 📝 Logs

Les logs sont configurés avec SLF4J/Logback :
- Niveau INFO par défaut
- Logs détaillés sur les événements Kafka reçus
- Logs d'erreur en cas d'échec de traitement

## 🐛 Dépannage

### MongoDB ne démarre pas
```bash
# Vérifier le statut
mongosh
# ou
mongo

# Créer le répertoire de données si nécessaire
mkdir -p /data/db  # Linux/Mac
mkdir C:\data\db   # Windows
```

### Kafka ne démarre pas
```bash
# Vérifier que le port 9092 n'est pas déjà utilisé
netstat -an | grep 9092  # Linux/Mac
netstat -an | findstr 9092  # Windows
```

### Le service ne reçoit pas d'événements Kafka
1. Vérifier que Kafka est démarré
2. Vérifier que les topics existent : 
   ```bash
   kafka-topics.sh --list --bootstrap-server localhost:9092
   ```
3. Vérifier les logs du service pour les erreurs de connexion

## 🔗 Intégration avec les Autres Services

### Services Producteurs d'Événements

- **machine-service** → doit publier sur `machine.events`
- **event-service** → déjà publié sur `telemetry.received`
- **alert-service** → déjà publié sur `alert.created`, doit ajouter `alert.events`
- **spare-parts-service** → doit publier sur `spare-parts.events`

### Exemple de Consommation

Le frontend Angular peut appeler :
```typescript
// Dashboard complet
this.http.get('http://localhost:8080/analytics-service/api/analytics/dashboard')

// Statistiques machines uniquement
this.http.get('http://localhost:8080/analytics-service/api/analytics/machines')
```

(via la gateway sur le port 8080)

## 📄 Licence

Apache 2.0
