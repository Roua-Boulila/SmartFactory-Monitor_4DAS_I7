package com.smartfactory.machine.repository;

import com.smartfactory.machine.entity.Machine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository pour les opérations CRUD sur les machines
 */
@Repository
public interface MachineRepository extends JpaRepository<Machine, Long> {

    /**
     * Recherche une machine par sa référence
     * @param reference la référence de la machine
     * @return Optional contenant la machine si elle existe
     */
    Optional<Machine> findByReference(String reference);

    /**
     * Vérifie si une machine existe avec la référence donnée
     * @param reference la référence à vérifier
     * @return true si une machine existe avec cette référence
     */
    boolean existsByReference(String reference);
}
