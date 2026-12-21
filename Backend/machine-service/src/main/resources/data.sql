-- Données de test pour le microservice Machine
-- Ces données seront insérées automatiquement au démarrage de l'application

-- Supprimer les données existantes (optionnel)
-- DELETE FROM machines;

-- Insertion de 5 machines de test
INSERT INTO machines (id, name, reference, description, location, status) VALUES 
(1, 'Machine de découpe laser', 'LASER-001', 'Machine de découpe laser haute précision pour métaux', 'Atelier A - Zone 1', 'RUNNING'),
(2, 'Fraiseuse CNC', 'CNC-001', 'Fraiseuse à commande numérique 5 axes', 'Atelier A - Zone 2', 'RUNNING'),
(3, 'Presse hydraulique', 'PRESS-001', 'Presse hydraulique 500 tonnes', 'Atelier B - Zone 1', 'STOPPED'),
(4, 'Robot de soudage', 'ROBOT-001', 'Robot de soudage automatisé 6 axes', 'Atelier C - Zone 1', 'MAINTENANCE'),
(5, 'Tour automatique', 'TOUR-001', 'Tour automatique à commande numérique', 'Atelier A - Zone 3', 'RUNNING')
ON CONFLICT (id) DO NOTHING;

-- Réinitialiser la séquence pour les prochains IDs
SELECT setval('machines_id_seq', (SELECT MAX(id) FROM machines));
