package com.smartfactory.event.client;

import com.smartfactory.event.exception.MachineNotFoundException;
import com.smartfactory.event.exception.MachineServiceUnavailableException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * Implémentation de {@link MachineServiceClient} basée sur OpenFeign.
 * Délègue l'appel HTTP à {@link MachineServiceFeignClient} et traduit
 * les exceptions Feign en exceptions métier.
 */
@Component
@Primary
@RequiredArgsConstructor
@Slf4j
public class FeignMachineServiceClient implements MachineServiceClient {

    private final MachineServiceFeignClient feignClient;

    @Override
    public void checkMachineExists(Long machineId) {
        try {
            feignClient.getMachineById(machineId);
            log.debug("Machine {} verified via machine-service", machineId);
        } catch (FeignException.NotFound e) {
            log.warn("Machine {} not found in machine-service", machineId);
            throw new MachineNotFoundException(machineId);
        } catch (FeignException e) {
            log.error("machine-service unavailable while checking machineId={}: {}", machineId, e.getMessage());
            throw new MachineServiceUnavailableException(
                    "machine-service unavailable: " + e.getMessage());
        }
    }
}
