package com.smartfactory.event.service;

import com.smartfactory.event.client.MachineServiceClient;
import com.smartfactory.event.dto.EventRequest;
import com.smartfactory.event.dto.EventResponse;
import com.smartfactory.event.exception.EventNotFoundException;
import com.smartfactory.event.exception.InvalidRequestException;
import com.smartfactory.event.messaging.EventPublisher;
import com.smartfactory.event.model.Event;
import com.smartfactory.event.model.EventStatus;
import com.smartfactory.event.model.EventType;
import com.smartfactory.event.model.Sensor;
import com.smartfactory.event.repository.EventRepository;
import com.smartfactory.event.repository.SensorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class EventService {

    private static final Logger log = LoggerFactory.getLogger(EventService.class);

    private final EventRepository eventRepository;
    private final SensorRepository sensorRepository;

    // Points d'integration : optionnels. Si aucune implementation n'existe
    // (machine-service / Kafka pas encore branches), le service fonctionne quand meme.
    private final ObjectProvider<MachineServiceClient> machineClient;
    private final ObjectProvider<EventPublisher> publisher;

    public EventService(EventRepository eventRepository,
                        SensorRepository sensorRepository,
                        ObjectProvider<MachineServiceClient> machineClient,
                        ObjectProvider<EventPublisher> publisher) {
        this.eventRepository = eventRepository;
        this.sensorRepository = sensorRepository;
        this.machineClient = machineClient;
        this.publisher = publisher;
    }

    /**
     * 1. verifie la machine aupres de machine-service (si le client est branche)
     * 2. retrouve ou cree le capteur
     * 3. enregistre l'evenement (RECEIVED)
     * 4. le publie sur Kafka (si le publisher est branche) : PUBLISHED ou FAILED
     */
    @Transactional
    public EventResponse recordEvent(EventRequest request) {
        MachineServiceClient client = machineClient.getIfAvailable();
        if (client != null) {
            client.checkMachineExists(request.machineId());
        } else {
            log.warn("Aucun client machine-service : machineId={} non verifie", request.machineId());
        }

        Sensor sensor = sensorRepository
                .findByMachineIdAndType(request.machineId(), request.type())
                .orElseGet(() -> createSensor(request));

        Event event = new Event();
        event.setSensor(sensor);
        event.setValue(request.value());
        event.setTimestamp(request.timestamp() != null ? request.timestamp() : LocalDateTime.now());
        event.setStatus(EventStatus.RECEIVED);
        event = eventRepository.save(event);

        EventPublisher pub = publisher.getIfAvailable();
        if (pub != null) {
            try {
                if (pub.publish(event)) {
                    event.setStatus(EventStatus.PUBLISHED);
                }
            } catch (Exception e) {
                log.error("Echec de publication de l'evenement {}", event.getId(), e);
                event.setStatus(EventStatus.FAILED);
            }
        } else {
            log.warn("Aucun publisher Kafka : evenement {} reste en statut RECEIVED", event.getId());
        }
        return toResponse(event);
    }

    @Transactional(readOnly = true)
    public Page<EventResponse> getEvents(Pageable pageable) {
        return eventRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public EventResponse getEvent(Long id) {
        return eventRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new EventNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Page<EventResponse> getEventsByMachine(Long machineId, Pageable pageable) {
        return eventRepository.findBySensor_MachineId(machineId, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<EventResponse> getEventsByType(EventType type, Pageable pageable) {
        return eventRepository.findBySensor_Type(type, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<EventResponse> getEventsByRange(LocalDateTime from, LocalDateTime to, Pageable pageable) {
        if (from.isAfter(to)) {
            throw new InvalidRequestException("'from' doit etre anterieur ou egal a 'to'");
        }
        return eventRepository.findByTimestampBetween(from, to, pageable).map(this::toResponse);
    }

    private Sensor createSensor(EventRequest request) {
        Sensor sensor = new Sensor();
        sensor.setMachineId(request.machineId());
        sensor.setType(request.type());
        sensor.setUnit(request.unit());
        return sensorRepository.save(sensor);
    }

    private EventResponse toResponse(Event e) {
        Sensor s = e.getSensor();
        return new EventResponse(e.getId(), s.getId(), s.getMachineId(), s.getType(),
                s.getUnit(), e.getValue(), e.getTimestamp(), e.getStatus());
    }
}
