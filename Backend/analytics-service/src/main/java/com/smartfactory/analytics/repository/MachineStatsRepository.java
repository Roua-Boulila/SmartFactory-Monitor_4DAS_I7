package com.smartfactory.analytics.repository;

import com.smartfactory.analytics.document.MachineStats;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository pour l'accès aux statistiques des machines dans MongoDB.
 */
@Repository
public interface MachineStatsRepository extends MongoRepository<MachineStats, String> {
}
