package com.smartfactory.machine.service;

import com.smartfactory.machine.dto.MachineRequestDTO;
import com.smartfactory.machine.dto.MachineResponseDTO;

import java.util.List;

/**
 * Interface définissant les services métier pour la gestion des machines
 */
public interface MachineService {

    /**
     * Crée une nouvelle machine
     * @param requestDTO les données de la machine à créer
     * @return la machine créée
     */
    MachineResponseDTO createMachine(MachineRequestDTO requestDTO);

    /**
     * Récupère toutes les machines
     * @return liste de toutes les machines
     */
    List<MachineResponseDTO> getAllMachines();

    /**
     * Récupère une machine par son ID
     * @param id l'identifiant de la machine
     * @return la machine trouvée
     */
    MachineResponseDTO getMachineById(Long id);

    /**
     * Met à jour une machine existante
     * @param id l'identifiant de la machine à modifier
     * @param requestDTO les nouvelles données de la machine
     * @return la machine mise à jour
     */
    MachineResponseDTO updateMachine(Long id, MachineRequestDTO requestDTO);

    /**
     * Supprime une machine
     * @param id l'identifiant de la machine à supprimer
     */
    void deleteMachine(Long id);
}
