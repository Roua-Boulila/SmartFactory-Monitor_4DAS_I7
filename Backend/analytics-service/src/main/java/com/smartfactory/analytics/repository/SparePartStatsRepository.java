package com.smartfactory.analytics.repository;

import com.smartfactory.analytics.document.SparePartStats;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository pour l'accès aux statistiques des pièces de rechange dans MongoDB.
 */
@Repository
public interface SparePartStatsRepository extends MongoRepository<SparePartStats, String> {
}
