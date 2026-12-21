package com.smartfactory.machine.dto;

import com.smartfactory.machine.entity.Machine;
import com.smartfactory.machine.entity.MachineStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour les réponses contenant les informations d'une machine
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MachineResponseDTO {

    private Long id;
    private String name;
    private String reference;
    private String description;
    private String location;
    private MachineStatus status;

    /**
     * Convertit une entité Machine en MachineResponseDTO
     */
    public static MachineResponseDTO fromEntity(Machine machine) {
        return new MachineResponseDTO(
            machine.getId(),
            machine.getName(),
            machine.getReference(),
            machine.getDescription(),
            machine.getLocation(),
            machine.getStatus()
        );
    }
}
