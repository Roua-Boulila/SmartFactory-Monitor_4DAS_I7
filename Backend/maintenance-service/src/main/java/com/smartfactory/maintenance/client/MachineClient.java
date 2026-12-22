package com.smartfactory.maintenance.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "machine-service", url = "${clients.machine-service.url:}")
public interface MachineClient {

    @GetMapping("/api/machines/{id}")
    MachineDto getMachine(@PathVariable("id") Long id);
}
