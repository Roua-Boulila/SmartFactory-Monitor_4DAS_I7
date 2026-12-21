package com.smartfactory.machine.service;

import com.smartfactory.machine.dto.MachineRequestDTO;
import com.smartfactory.machine.dto.MachineResponseDTO;
import com.smartfactory.machine.entity.Machine;
import com.smartfactory.machine.exception.DuplicateReferenceException;
import com.smartfactory.machine.exception.MachineNotFoundException;
import com.smartfactory.machine.repository.MachineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implémentation des services métier pour la gestion des machines
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MachineServiceImpl implements MachineService {

    private final MachineRepository machineRepository;

    @Override
    @Transactional
    public MachineResponseDTO createMachine(MachineRequestDTO requestDTO) {
        log.info("Création d'une nouvelle machine avec la référence: {}", requestDTO.getReference());
        
        // Vérifier si la référence existe déjà
        if (machineRepository.existsByReference(requestDTO.getReference())) {
            log.warn("Tentative de création d'une machine avec une référence déjà existante: {}", 
                requestDTO.getReference());
            throw new DuplicateReferenceException(requestDTO.getReference());
        }
        
        Machine machine = new Machine();
        machine.setName(requestDTO.getName());
        machine.setReference(requestDTO.getReference());
        machine.setDescription(requestDTO.getDescription());
        machine.setLocation(requestDTO.getLocation());
        machine.setStatus(requestDTO.getStatus());
        
        Machine savedMachine = machineRepository.save(machine);
        log.info("Machine créée avec succès - ID: {}, Référence: {}", 
            savedMachine.getId(), savedMachine.getReference());
        
        return MachineResponseDTO.fromEntity(savedMachine);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MachineResponseDTO> getAllMachines() {
        log.info("Récupération de toutes les machines");
        List<Machine> machines = machineRepository.findAll();
        log.info("Nombre de machines trouvées: {}", machines.size());
        
        return machines.stream()
            .map(MachineResponseDTO::fromEntity)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MachineResponseDTO getMachineById(Long id) {
        log.info("Recherche de la machine avec l'ID: {}", id);
        Machine machine = machineRepository.findById(id)
            .orElseThrow(() -> {
                log.warn("Machine avec l'ID {} introuvable", id);
                return new MachineNotFoundException(id);
            });
        
        log.info("Machine trouvée - ID: {}, Référence: {}", machine.getId(), machine.getReference());
        return MachineResponseDTO.fromEntity(machine);
    }

    @Override
    @Transactional
    public MachineResponseDTO updateMachine(Long id, MachineRequestDTO requestDTO) {
        log.info("Mise à jour de la machine avec l'ID: {}", id);
        
        Machine machine = machineRepository.findById(id)
            .orElseThrow(() -> {
                log.warn("Machine avec l'ID {} introuvable pour mise à jour", id);
                return new MachineNotFoundException(id);
            });
        
        // Vérifier si la nouvelle référence existe déjà (si elle a changé)
        if (!machine.getReference().equals(requestDTO.getReference()) && 
            machineRepository.existsByReference(requestDTO.getReference())) {
            log.warn("Tentative de modification avec une référence déjà existante: {}", 
                requestDTO.getReference());
            throw new DuplicateReferenceException(requestDTO.getReference());
        }
        
        machine.setName(requestDTO.getName());
        machine.setReference(requestDTO.getReference());
        machine.setDescription(requestDTO.getDescription());
        machine.setLocation(requestDTO.getLocation());
        machine.setStatus(requestDTO.getStatus());
        
        Machine updatedMachine = machineRepository.save(machine);
        log.info("Machine mise à jour avec succès - ID: {}, Référence: {}", 
            updatedMachine.getId(), updatedMachine.getReference());
        
        return MachineResponseDTO.fromEntity(updatedMachine);
    }

    @Override
    @Transactional
    public void deleteMachine(Long id) {
        log.info("Suppression de la machine avec l'ID: {}", id);
        
        if (!machineRepository.existsById(id)) {
            log.warn("Machine avec l'ID {} introuvable pour suppression", id);
            throw new MachineNotFoundException(id);
        }
        
        machineRepository.deleteById(id);
        log.info("Machine avec l'ID {} supprimée avec succès", id);
    }
}
