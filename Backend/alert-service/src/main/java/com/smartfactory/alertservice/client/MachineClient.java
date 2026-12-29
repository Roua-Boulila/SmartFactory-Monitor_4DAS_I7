package com.smartfactory.alertservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client Feign vers machine-service.
 *
 * <p>Utilisé par alert-service pour enrichir les logs et messages d'alerte
 * avec le nom et la localisation de la machine concernée.</p>
 *
 * <p>Appel optionnel : si machine-service est indisponible, l'alerte
 * est créée avec les informations disponibles (machineId seul).</p>
 */
@FeignClient(name = "MACHINE-SERVICE")
public interface MachineClient {

    @GetMapping("/api/machines/{id}")
    MachineDTO getMachineById(@PathVariable("id") Long id);
}
