package com.smartfactory.analytics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

/**
 * Application principale du microservice Analytics.
 * 
 * Ce service centralise les statistiques et métriques de SmartFactory Monitor :
 * - Statistiques des machines (total, répartition par statut)
 * - Statistiques des événements (total, par type, tendances)
 * - Statistiques des alertes (par sévérité, par statut)
 * - Statistiques des pièces de rechange (stock, critiques)
 * 
 * Technologies :
 * - MongoDB pour le stockage des données analytiques
 * - Kafka pour la consommation des événements métier
 * - OpenFeign pour les appels REST aux autres microservices
 */
@SpringBootApplication
@EnableFeignClients
@EnableMongoAuditing
public class AnalyticsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AnalyticsServiceApplication.class, args);
    }
}
