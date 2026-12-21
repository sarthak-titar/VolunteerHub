package com.volunteerhub.controller;

import com.volunteerhub.dto.EventDto;
import com.volunteerhub.model.Event;
import com.volunteerhub.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.ArrayList;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/events")
public class EventRestController {
    private final EventService eventService;

    public EventRestController(EventService eventService) { this.eventService = eventService; }

    @GetMapping
    public List<EventDto> all() {
        List<EventDto> result = new ArrayList<>();
        for (Event event : eventService.findAll()) result.add(EventDto.from(event));
        return result;
    }

    @GetMapping("/{id}")
    public EventDto one(@PathVariable Long id) {
        return EventDto.from(eventService.get(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventDto create(@Valid @RequestBody EventDto dto) {
        Event e = new Event();
        dto.copyTo(e);
        eventService.save(e);
        return EventDto.from(e);
    }

    @PutMapping("/{id}")
    public EventDto update(@PathVariable Long id, @Valid @RequestBody EventDto dto) {
        Event e = eventService.get(id);
        dto.copyTo(e);
        eventService.save(e);
        return EventDto.from(e);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { eventService.delete(id); }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> notFound() {
        return ResponseEntity.status(404).body("Not found");
    }
}