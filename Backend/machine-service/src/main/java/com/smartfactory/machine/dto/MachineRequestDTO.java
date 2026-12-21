package com.smartfactory.machine.dto;

import com.smartfactory.machine.entity.MachineStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour les requêtes de création et modification de machines
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MachineRequestDTO {

    @NotBlank(message = "Le nom de la machine est obligatoire")
    private String name;

    @NotBlank(message = "La référence de la machine est obligatoire")
    private String reference;

    private String description;

    @NotBlank(message = "L'emplacement de la machine est obligatoire")
    private String location;

    @NotNull(message = "Le statut de la machine est obligatoire")
    private MachineStatus status;
}
