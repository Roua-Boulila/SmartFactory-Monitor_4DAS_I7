package com.smartfactory.maintenance.repository;

import com.smartfactory.maintenance.domain.Intervention;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InterventionRepository
        extends JpaRepository<Intervention, Long>, JpaSpecificationExecutor<Intervention> {

    boolean existsByIdAlerte(Long idAlerte);

    /** Comptages par statut, type et priorite (idMachine null : toutes les machines). */
    @Query("""
            select new com.smartfactory.maintenance.repository.Comptage(i.statut, i.type, i.priorite, count(i))
            from Intervention i
            where :idMachine is null or i.idMachine = :idMachine
            group by i.statut, i.type, i.priorite""")
    List<Comptage> compter(@Param("idMachine") Long idMachine);

    @Query("""
            select avg(r.dureeMinutes) from Intervention i join i.rapport r
            where :idMachine is null or i.idMachine = :idMachine""")
    Double dureeMoyenneMinutes(@Param("idMachine") Long idMachine);
}
