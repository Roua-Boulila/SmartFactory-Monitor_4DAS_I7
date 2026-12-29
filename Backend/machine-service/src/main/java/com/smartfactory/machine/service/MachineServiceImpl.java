package com.smartfactory.machine.service;

import com.smartfactory.machine.dto.MachineRequestDTO;
import com.smartfactory.machine.dto.MachineResponseDTO;
import com.smartfactory.machine.dto.kafka.MachineEvent;
import com.smartfactory.machine.entity.Machine;
import com.smartfactory.machine.entity.MachineStatus;
import com.smartfactory.machine.exception.DuplicateReferenceException;
import com.smartfactory.machine.exception.MachineNotFoundException;
import com.smartfactory.machine.kafka.MachineEventProducer;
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
    private final MachineEventProducer machineEventProducer;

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
        
        // Publier événement Kafka
        publishMachineCreatedEvent(savedMachine);
        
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
        
        // Sauvegarder le statut précédent pour détecter les changements
        MachineStatus previousStatus = machine.getStatus();
        
        machine.setName(requestDTO.getName());
        machine.setReference(requestDTO.getReference());
        machine.setDescription(requestDTO.getDescription());
        machine.setLocation(requestDTO.getLocation());
        machine.setStatus(requestDTO.getStatus());
        
        Machine updatedMachine = machineRepository.save(machine);
        log.info("Machine mise à jour avec succès - ID: {}, Référence: {}", 
            updatedMachine.getId(), updatedMachine.getReference());
        
        // Publier événement Kafka
        publishMachineUpdatedEvent(updatedMachine, previousStatus);
        
        return MachineResponseDTO.fromEntity(updatedMachine);
    }

    @Override
    @Transactional
    public void deleteMachine(Long id) {
        log.info("Suppression de la machine avec l'ID: {}", id);
        
        Machine machine = machineRepository.findById(id)
            .orElseThrow(() -> {
                log.warn("Machine avec l'ID {} introuvable pour suppression", id);
                return new MachineNotFoundException(id);
            });
        
        machineRepository.deleteById(id);
        log.info("Machine avec l'ID {} supprimée avec succès", id);
        
        // Publier événement Kafka
        publishMachineDeletedEvent(machine);
    }
    
    /**
     * Publie un événement Kafka lors de la création d'une machine.
     */
    private void publishMachineCreatedEvent(Machine machine) {
        try {
            MachineEvent event = MachineEvent.builder()
                    .eventType("CREATED")
                    .machineId(machine.getId())
                    .machineName(machine.getName())
                    .machineReference(machine.getReference())
                    .status(machine.getStatus().name())
                    .build();
            
            machineEventProducer.publishMachineEvent(event);
        } catch (Exception e) {
            log.error("Failed to publish CREATED event for machine {}: {}", 
                    machine.getId(), e.getMessage(), e);
            // Ne pas bloquer l'opération si Kafka échoue
        }
    }
    
    /**
     * Publie un événement Kafka lors de la mise à jour d'une machine.
     */
    private void publishMachineUpdatedEvent(Machine machine, MachineStatus previousStatus) {
        try {
            String eventType = (previousStatus != machine.getStatus()) ? "STATUS_CHANGED" : "UPDATED";
            
            MachineEvent event = MachineEvent.builder()
                    .eventType(eventType)
                    .machineId(machine.getId())
                    .machineName(machine.getName())
                    .machineReference(machine.getReference())
                    .status(machine.getStatus().name())
                    .previousStatus(previousStatus != null ? previousStatus.name() : null)
                    .build();
            
            machineEventProducer.publishMachineEvent(event);
        } catch (Exception e) {
            log.error("Failed to publish UPDATE event for machine {}: {}", 
                    machine.getId(), e.getMessage(), e);
            // Ne pas bloquer l'opération si Kafka échoue
        }
    }
    
    /**
     * Publie un événement Kafka lors de la suppression d'une machine.
     */
    private void publishMachineDeletedEvent(Machine machine) {
        try {
            MachineEvent event = MachineEvent.builder()
                    .eventType("DELETED")
                    .machineId(machine.getId())
                    .machineName(machine.getName())
                    .machineReference(machine.getReference())
                    .status(machine.getStatus().name())
                    .build();
            
            machineEventProducer.publishMachineEvent(event);
        } catch (Exception e) {
            log.error("Failed to publish DELETED event for machine {}: {}", 
                    machine.getId(), e.getMessage(), e);
            // Ne pas bloquer l'opération si Kafka échoue
        }
    }
}
