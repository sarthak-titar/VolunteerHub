package com.volunteerhub.service;

import com.volunteerhub.model.Category;
import com.volunteerhub.model.Event;
import com.volunteerhub.repository.CategoryRepository;
import com.volunteerhub.repository.EventRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class EventService {
    private final EventRepository events;
    private final CategoryRepository categories;

public EventService(EventRepository events, CategoryRepository categories) {
        this.events = events;
        this.categories = categories;
    }

public List<Event> findAll() {
        return events.findAll();
    }

          public Event get(Long id) {
        return events.findById(id).orElseThrow();                    // error if the event does not exist
    }

// Search by keyword, filter by category, sort by date
    public List<Event> search(String keyword, Long categoryId, String order) {

        // Step 1: choose the sort order (asc = earliest first, desc = latest first)
        Sort sort;
        if ("desc".equals(order)) {
            sort = Sort.by(Sort.Direction.DESC, "eventDate");
        } else {
            sort = Sort.by(Sort.Direction.ASC, "eventDate");
        }
        // Step 2: get all events, or only the ones matching the keyword
        List<Event> list;
        if (keyword == null || keyword.isBlank()) {
            list = events.findAll(sort);
      } else {
            list = events.findByTitleContainingIgnoreCaseOrLocationContainingIgnoreCase(keyword, keyword, sort);
      
      
        }
 // Step 3: no category chosen, so return the list as it is
        if (categoryId == null) {
            return list;
        }

    // Step 4: category chosen, so keep only the events of that category
        List<Event> result = new ArrayList<>();
        for (Event event : list) {
            if (event.getCategory().getId().equals(categoryId)) {
                result.add(event);
           }
        }
        return result;
    }

    public void save(Event event) {
        // the form sends only the category id, so load the real category from the database
        Long categoryId = event.getCategory().getId();
        Category category = categories.findById(categoryId).orElseThrow();
        event.setCategory(category);
        events.save(event);
    }

    public void delete(Long id) {
        events.deleteById(id);
    }
}



