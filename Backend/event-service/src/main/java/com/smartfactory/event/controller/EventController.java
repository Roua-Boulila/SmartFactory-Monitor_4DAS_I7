package com.smartfactory.event.controller;

import com.smartfactory.event.dto.EventRequest;
import com.smartfactory.event.dto.EventResponse;
import com.smartfactory.event.model.EventType;
import com.smartfactory.event.service.EventService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    // 201 (+ Location), 400, 404 (machine inconnue), 503 (machine-service indisponible)
    @PostMapping
    public ResponseEntity<EventResponse> create(@Valid @RequestBody EventRequest request) {
        EventResponse created = service.recordEvent(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    // GET /api/events?page=0&size=20&sort=timestamp,desc
    @GetMapping
    public Page<EventResponse> list(
            @PageableDefault(size = 20, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.getEvents(pageable);
    }

    // 200, 404
    @GetMapping("/{id}")
    public EventResponse get(@PathVariable Long id) {
        return service.getEvent(id);
    }

    // 200
    @GetMapping("/machine/{machineId}")
    public Page<EventResponse> byMachine(
            @PathVariable Long machineId,
            @PageableDefault(size = 20, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.getEventsByMachine(machineId, pageable);
    }

    // 200, 400 (type inconnu)
    @GetMapping("/type/{type}")
    public Page<EventResponse> byType(
            @PathVariable EventType type,
            @PageableDefault(size = 20, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.getEventsByType(type, pageable);
    }

    // GET /api/events/range?from=2026-12-01T00:00:00&to=2026-12-31T23:59:59
    // 200, 400
    @GetMapping("/range")
    public Page<EventResponse> byRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @PageableDefault(size = 20, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.getEventsByRange(from, to, pageable);
    }
}
