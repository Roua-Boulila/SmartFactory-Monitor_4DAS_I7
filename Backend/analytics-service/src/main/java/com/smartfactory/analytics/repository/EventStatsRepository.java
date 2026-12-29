package com.smartfactory.analytics.repository;

import com.smartfactory.analytics.document.EventStats;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository pour l'accès aux statistiques des événements dans MongoDB.
 */
@Repository
public interface EventStatsRepository extends MongoRepository<EventStats, String> {
}
