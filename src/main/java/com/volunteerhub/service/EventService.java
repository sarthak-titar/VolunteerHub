package com.volunteerhub.service;

import com.volunteerhub.model.Event;
import com.volunteerhub.repository.CategoryRepository;
import com.volunteerhub.repository.EventRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.ArrayList;

@Service
public class EventService {
    private final EventRepository events;
    private final CategoryRepository categories;

    public EventService(EventRepository events, CategoryRepository categories) {
        this.events = events; this.categories = categories;
    }

    public List<Event> findAll() { return events.findAll(); }

    public Event get(Long id) { return events.findById(id).orElseThrow(); }

    public List<Event> search(String keyword, Long categoryId, String order) {
        Sort sort = Sort.by("desc".equals(order) ? Sort.Direction.DESC : Sort.Direction.ASC, "eventDate");
        List<Event> list = (keyword == null || keyword.isBlank())
                ? events.findAll(sort)
                : events.findByTitleContainingIgnoreCaseOrLocationContainingIgnoreCase(keyword, keyword, sort);
        if (categoryId != null) {
            List<Event> filtered = new ArrayList<>();
            for (Event event : list) {
                if (event.getCategory().getId().equals(categoryId)) filtered.add(event);
            }
            return filtered;
        }
        return list;
    }

    public void save(Event event) {
        event.setCategory(categories.findById(event.getCategory().getId()).orElseThrow());
        events.save(event);
    }

    public void delete(Long id) { events.deleteById(id); }
}