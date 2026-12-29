package com.smartfactory.maintenance.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client Feign vers machine-service.
 *
 * <p>Le nom "MACHINE-SERVICE" correspond à spring.application.name dans machine-service.
 * Eureka résout le nom sans tenir compte de la casse. L'URL est vide : découverte via Eureka.
 * Si MACHINE_SERVICE_URL est défini (env Docker), l'URL directe est utilisée à la place.</p>
 */
@FeignClient(name = "MACHINE-SERVICE", url = "${clients.machine-service.url:}")
public interface MachineClient {

    @GetMapping("/api/machines/{id}")
    MachineDto getMachine(@PathVariable("id") Long id);
}
