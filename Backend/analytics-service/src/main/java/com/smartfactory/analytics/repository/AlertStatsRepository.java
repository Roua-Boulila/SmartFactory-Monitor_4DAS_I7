package com.smartfactory.analytics.repository;

import com.smartfactory.analytics.document.AlertStats;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository pour l'accès aux statistiques des alertes dans MongoDB.
 */
@Repository
public interface AlertStatsRepository extends MongoRepository<AlertStats, String> {
}
