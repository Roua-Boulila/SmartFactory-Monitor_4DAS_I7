package com.smartfactory.maintenance.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "spare-parts-service", url = "${clients.spare-parts-service.url:}")
public interface SparePartsClient {

    @PostMapping("/api/v1/reservations")
    ReservationResponse reserver(@RequestBody ReservationRequest request);

    @GetMapping("/api/v1/reservations")
    List<ReservationResponse> lister(@RequestParam("interventionId") Long interventionId);

    @PutMapping("/api/v1/reservations/{id}/annuler")
    ReservationResponse annuler(@PathVariable("id") Long id);
}
