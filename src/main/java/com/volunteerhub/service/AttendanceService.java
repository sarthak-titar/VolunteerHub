package com.volunteerhub.service;

import com.volunteerhub.model.Registration;
import com.volunteerhub.model.User;
import com.volunteerhub.repository.RegistrationRepository;
import com.volunteerhub.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;

@Service
public class AttendanceService {
    private final RegistrationRepository regs;
    private final UserRepository users;

    public AttendanceService(RegistrationRepository regs, UserRepository users) {
        this.regs = regs; this.users = users;
    }

    public Registration mark(Long registrationId, boolean attended, int hours) {
        Registration r = regs.findById(registrationId).orElseThrow();
        if (!"ACCEPTED".equals(r.getStatus()))
            throw new IllegalStateException("Only accepted volunteers can attend.");
        if (r.getEvent().getEventDate().isAfter(LocalDate.now()))
            throw new IllegalStateException("Attendance can be marked only on or after the event date.");
        r.setAttended(attended);
        r.setHours(attended ? Math.max(hours, 0) : 0);
        return regs.save(r);
    }

    public int totalHours(String email) {
        User me = users.findByEmail(email).orElseThrow();
        int total = 0;
        for (Registration r : regs.findByUser(me)) {
            if (r.isAttended()) total += r.getHours();
        }
        return total;
    }
}