package com.volunteerhub.service;

import com.volunteerhub.model.*;
import com.volunteerhub.repository.*;
import org.springframework.stereotype.Service;

@Service
public class FeedbackService {
    private final UserRepository users;
    private final EventRepository events;
    private final RegistrationRepository regs;
    private final FeedbackRepository feedbacks;

    public FeedbackService(UserRepository users, EventRepository events,
                           RegistrationRepository regs, FeedbackRepository feedbacks) {
        this.users = users; this.events = events; this.regs = regs; this.feedbacks = feedbacks;
    }

    public void submit(String email, Long eventId, int rating, String comment) {
        User me = users.findByEmail(email).orElseThrow();
        Event event = events.findById(eventId).orElseThrow();

        boolean attended = regs.findByUserAndEvent(me, event).map(Registration::isAttended).orElse(false);
        if (!attended)
            throw new IllegalStateException("Only volunteers who attended can give feedback.");
        if (feedbacks.existsByUserAndEvent(me, event))
            throw new IllegalStateException("You have already given feedback for this event.");
        if (rating < 1 || rating > 5)
            throw new IllegalStateException("Rating must be between 1 and 5.");

        Feedback f = new Feedback();
        f.setUser(me);
        f.setEvent(event);
        f.setRating(rating);
        f.setComment(comment);
        feedbacks.save(f);
    }
}