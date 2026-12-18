package com.volunteerhub.controller;

import com.volunteerhub.service.EventService;
import com.volunteerhub.service.FeedbackService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class FeedbackController {
    private final EventService eventService;
    private final FeedbackService feedbackService;

    public FeedbackController(EventService eventService, FeedbackService feedbackService) {
        this.eventService = eventService; this.feedbackService = feedbackService;
    }

    @GetMapping("/events/{id}/feedback")
    public String form(@PathVariable Long id, Model model) {
        model.addAttribute("event", eventService.get(id));
        return "feedback-form";
    }

    @PostMapping("/events/{id}/feedback")
    public String submit(@PathVariable Long id, @RequestParam int rating,
                         @RequestParam(defaultValue = "") String comment,
                         Authentication auth, RedirectAttributes ra) {
        try {
            feedbackService.submit(auth.getName(), id, rating, comment);
            ra.addFlashAttribute("msg", "Thank you for your feedback!");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/my-registrations";
    }
}