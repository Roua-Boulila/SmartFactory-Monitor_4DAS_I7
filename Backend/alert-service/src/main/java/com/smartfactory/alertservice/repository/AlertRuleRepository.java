package com.smartfactory.alertservice.repository;

import com.smartfactory.alertservice.entity.AlertRule;
import com.smartfactory.alertservice.enums.MetricType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {

    /** Toutes les règles actives (enabled = true). */
    List<AlertRule> findByEnabledTrue();

    /** Règles actives pour un type de métrique donné. */
    List<AlertRule> findByMetricTypeAndEnabledTrue(MetricType metricType);

    /** Vérifie si une règle avec ce nom existe déjà. */
    boolean existsByName(String name);
}
