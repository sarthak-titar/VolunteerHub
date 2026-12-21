package com.volunteerhub.dto;

import com.volunteerhub.model.Category;
import com.volunteerhub.model.Event;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record EventDto(
        Long id,
        @NotBlank String title,
        String description,
        @NotBlank String location,
        @NotNull LocalDate eventDate,
        @Min(1) int maxVolunteers,
        @NotNull Long categoryId,
        String categoryName) {

    public static EventDto from(Event e) {
        return new EventDto(e.getId(), e.getTitle(), e.getDescription(), e.getLocation(),
                e.getEventDate(), e.getMaxVolunteers(),
                e.getCategory().getId(), e.getCategory().getName());
    }

    public void copyTo(Event e) {
        e.setTitle(title);
        e.setDescription(description);
        e.setLocation(location);
        e.setEventDate(eventDate);
        e.setMaxVolunteers(maxVolunteers);
        Category c = new Category();
        c.setId(categoryId);
        e.setCategory(c);               // EventService.save() loads the real category
    }
}