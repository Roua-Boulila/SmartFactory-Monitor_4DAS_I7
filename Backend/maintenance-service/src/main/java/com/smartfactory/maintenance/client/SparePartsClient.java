package com.smartfactory.maintenance.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "spare-parts-service", url = "${clients.spare-parts-service.url:}")
public interface SparePartsClient {

    @PostMapping("/api/reservations")
    ReservationResponse reserver(@RequestBody ReservationRequest request);
}
