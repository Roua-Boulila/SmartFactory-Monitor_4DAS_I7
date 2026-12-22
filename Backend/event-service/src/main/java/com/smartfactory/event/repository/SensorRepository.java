package com.smartfactory.event.repository;

import com.smartfactory.event.model.EventType;
import com.smartfactory.event.model.Sensor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SensorRepository extends JpaRepository<Sensor, Long> {

    List<Sensor> findByMachineId(Long machineId);

    Optional<Sensor> findByMachineIdAndType(Long machineId, EventType type);
}
