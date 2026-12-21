package com.volunteerhub.service;

import com.volunteerhub.model.*;
import com.volunteerhub.repository.*;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

@Service
public class RegistrationService {
    private final RegistrationRepository regs;
    private final UserRepository users;
    private final EventRepository events;

    public RegistrationService(RegistrationRepository regs, UserRepository users, EventRepository events) {
        this.regs = regs; this.users = users; this.events = events;
    }

    public synchronized Event register(String email, Long eventId) {
        User me = users.findByEmail(email).orElseThrow();
        if (me.getRole().equals("ADMIN"))
            throw new IllegalStateException("Admins cannot register as volunteers.");
        Event event = events.findById(eventId).orElseThrow();

        if (isClosed(event))
            throw new IllegalStateException("This event has already taken place.");
        if (regs.existsByUserAndEvent(me, event))
            throw new IllegalStateException("You have already registered for this event.");
        if (slotsLeft(event) <= 0)
            throw new IllegalStateException("Sorry, this event is full.");

        Registration r = new Registration();
        r.setUser(me);
        r.setEvent(event);
        regs.save(r);
        return event;
    }

    public synchronized void decide(Long eventId, Long regId, String status) {
        Registration r = regs.findById(regId).orElseThrow();
        if (!r.getEvent().getId().equals(eventId) || !"PENDING".equals(r.getStatus()))
            throw new IllegalStateException("This request cannot be changed.");
        if (!"ACCEPTED".equals(status) && !"REJECTED".equals(status))
            throw new IllegalStateException("Invalid decision.");
        r.setStatus(status);
        r.setNotificationUnread(true);
        regs.save(r);
    }

    public void readNotifications(String email) {
        for (Registration r : myRegistrations(email)) {
            if (r.isNotificationUnread()) {
                r.setNotificationUnread(false);
                regs.save(r);
            }
        }
    }

    public void cancel(String email, Long registrationId) {
        Registration r = regs.findById(registrationId).orElseThrow();
        if (!r.getUser().getEmail().equals(email) || r.isAttended())
            throw new IllegalStateException("You cannot cancel this registration.");
        regs.delete(r);
    }

    public List<Registration> myRegistrations(String email) {
        return regs.findByUser(users.findByEmail(email).orElseThrow());
    }

    public Set<Long> myEventIds(String email) {
        Set<Long> ids = new HashSet<>();
        for (Registration r : myRegistrations(email)) {
            ids.add(r.getEvent().getId());
        }
        return ids;
    }

    public boolean isRegistered(String email, Event event) {
        return regs.existsByUserAndEvent(users.findByEmail(email).orElseThrow(), event);
    }

    public int slotsLeft(Event event) {
        return event.getMaxVolunteers() - (int) (regs.countByEvent(event) - regs.countByEventAndStatus(event, "REJECTED"));
    }

    public boolean isClosed(Event event) {
        return event.getEventDate().isBefore(LocalDate.now());
    }
}