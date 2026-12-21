package com.smartfactory.machine.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entité JPA représentant une machine dans le système SmartFactory
 */
@Entity
@Table(name = "machines")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Machine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom de la machine est obligatoire")
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "La référence de la machine est obligatoire")
    @Column(nullable = false, unique = true)
    private String reference;

    @Column(length = 500)
    private String description;

    @NotBlank(message = "L'emplacement de la machine est obligatoire")
    @Column(nullable = false)
    private String location;

    @NotNull(message = "Le statut de la machine est obligatoire")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MachineStatus status;
}
