package com.smartfactory.alertservice.entity;

import com.smartfactory.alertservice.enums.ComparisonOperator;
import com.smartfactory.alertservice.enums.MetricType;
import com.smartfactory.alertservice.enums.Severity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Règle de déclenchement d'une alerte.
 * Une règle définit la condition (métrique, opérateur, seuil) et la sévérité
 * associée. Elle peut générer plusieurs alertes au fil du temps.
 */
@Entity
@Table(name = "alert_rules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "metric_type", nullable = false)
    private MetricType metricType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ComparisonOperator operator;

    @Column(nullable = false)
    private Double threshold;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Severity severity;

    @Column(nullable = false)
    @Builder.Default
    private Boolean enabled = true;

    /**
     * Alertes générées par cette règle.
     * Utilise LAZY pour éviter de charger toutes les alertes à chaque lecture
     * de la règle. CascadeType.ALL + orphanRemoval pour suppression en cascade.
     */
    @OneToMany(mappedBy = "alertRule", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Alert> alerts = new ArrayList<>();
}
