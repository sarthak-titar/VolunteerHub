package com.volunteerhub.service;

import com.volunteerhub.model.Feedback;
import com.volunteerhub.repository.*;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DashboardService {
    private final EventRepository events;
    private final UserRepository users;
    private final RegistrationRepository regs;
    private final FeedbackRepository feedbacks;

    public DashboardService(EventRepository events, UserRepository users,
                            RegistrationRepository regs, FeedbackRepository feedbacks) {
        this.events = events; this.users = users; this.regs = regs; this.feedbacks = feedbacks;
    }

    public long totalEvents() { return events.count(); }
    public long totalUsers() { return users.countByRole("USER"); }
    public long totalRegistrations() { return regs.count(); }

    public double averageRating() {
        Double avg = feedbacks.averageRating();
        return avg == null ? 0.0 : avg;
    }

    public List<Feedback> allFeedback() { return feedbacks.findAll(); }
}