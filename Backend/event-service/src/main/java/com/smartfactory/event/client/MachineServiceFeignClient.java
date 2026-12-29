package com.smartfactory.event.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client Feign vers machine-service.
 *
 * <p>Le nom {@code MACHINE-SERVICE} correspond à {@code spring.application.name}
 * déclaré dans machine-service (en majuscules). Eureka est insensible à la casse
 * pour la résolution, mais le nom doit correspondre à ce qui est enregistré.</p>
 *
 * <p>L'URL est vide : la résolution passe par Eureka.</p>
 */
@FeignClient(name = "MACHINE-SERVICE", configuration = FeignClientConfig.class)
public interface MachineServiceFeignClient {

    @GetMapping("/api/machines/{id}")
    MachineDTO getMachineById(@PathVariable("id") Long id);
}
