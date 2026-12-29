-- =============================================================
-- SmartFactory Monitor — Initialisation des bases MySQL
-- Ce script est exécuté au premier démarrage du conteneur MySQL.
-- Les bases sont créées si elles n'existent pas déjà.
-- =============================================================

CREATE DATABASE IF NOT EXISTS alert_db       CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS event_db       CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS maintenance_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS spare_parts_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS keycloak_db    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Grants pour l'utilisateur root (déjà admin, mais explicite pour la lisibilité)
GRANT ALL PRIVILEGES ON alert_db.*       TO 'root'@'%';
GRANT ALL PRIVILEGES ON event_db.*       TO 'root'@'%';
GRANT ALL PRIVILEGES ON maintenance_db.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON spare_parts_db.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON keycloak_db.*    TO 'root'@'%';

FLUSH PRIVILEGES;
