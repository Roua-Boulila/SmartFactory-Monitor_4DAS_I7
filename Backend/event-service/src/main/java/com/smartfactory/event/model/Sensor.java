package com.smartfactory.event.model;

import jakarta.persistence.*;

/**
 * Un capteur d'une machine : il mesure UN type de grandeur.
 * Un capteur produit plusieurs evenements (1 -> *).
 */
@Entity
@Table(name = "sensors",
        uniqueConstraints = @UniqueConstraint(columnNames = {"machine_id", "type"}))
public class Sensor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EventType type;

    // Identifiant externe : la machine vit dans machine-service
    @Column(name = "machine_id", nullable = false)
    private Long machineId;

    @Column(length = 20)
    private String unit;

    public Sensor() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public EventType getType() { return type; }
    public void setType(EventType type) { this.type = type; }

    public Long getMachineId() { return machineId; }
    public void setMachineId(Long machineId) { this.machineId = machineId; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
}
