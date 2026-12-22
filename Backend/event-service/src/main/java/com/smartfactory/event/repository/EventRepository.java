package com.smartfactory.event.repository;

import com.smartfactory.event.model.Event;
import com.smartfactory.event.model.EventType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface EventRepository extends JpaRepository<Event, Long> {

    Page<Event> findBySensor_Id(Long sensorId, Pageable pageable);

    Page<Event> findBySensor_MachineId(Long machineId, Pageable pageable);

    Page<Event> findBySensor_Type(EventType type, Pageable pageable);

    Page<Event> findByTimestampBetween(LocalDateTime from, LocalDateTime to, Pageable pageable);
}
