package com.volunteerhub.controller;

import com.volunteerhub.model.Event;
import com.volunteerhub.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

@Controller
public class UserController {
    private final EventService eventService;
    private final CategoryService categoryService;
    private final RegistrationService regService;
    private final AttendanceService attendanceService;

    public UserController(EventService eventService, CategoryService categoryService,
                          RegistrationService regService, AttendanceService attendanceService) {
        this.eventService = eventService; this.categoryService = categoryService;
        this.regService = regService; this.attendanceService = attendanceService;
    }

    @GetMapping("/")
    public String home(Authentication auth) {
        if (auth.getAuthorities().contains(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))) {
            return "redirect:/admin/events";
        }
        return "redirect:/events";
    }

    @GetMapping("/events")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(defaultValue = "asc") String order,
                       Authentication auth, Model model) {
        order = order.equals("desc") ? "desc" : "asc";
        model.addAttribute("events", eventService.search(keyword, categoryId, order));
        model.addAttribute("myEventIds", regService.myEventIds(auth.getName()));
        model.addAttribute("keyword", keyword);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("order", order);
        model.addAttribute("today", LocalDate.now());
        return "events";
    }

    @GetMapping("/events/{id}")
    public String details(@PathVariable Long id, Authentication auth, Model model) {
        Event event = eventService.get(id);
        model.addAttribute("event", event);
        model.addAttribute("registered", regService.isRegistered(auth.getName(), event));
        model.addAttribute("slotsLeft", regService.slotsLeft(event));
        model.addAttribute("closed", regService.isClosed(event));
        return "event-details";
    }

    @PostMapping("/events/{id}/register")
    public String register(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        try {
            Event event = regService.register(auth.getName(), id);
            ra.addFlashAttribute("msg", "Request submitted. Awaiting admin approval for " + event.getTitle());
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/events";
    }

    @GetMapping("/my-registrations")
    public String mine(Authentication auth, Model model) {
        model.addAttribute("registrations", regService.myRegistrations(auth.getName()));
        model.addAttribute("totalHours", attendanceService.totalHours(auth.getName()));
        return "my-registrations";
    }

    @GetMapping("/notifications")
    public String notifications(Authentication auth, Model model) {
        model.addAttribute("registrations", regService.myRegistrations(auth.getName()));
        return "notifications";
    }

    @PostMapping("/notifications/read")
    public String readNotifications(Authentication auth) {
        regService.readNotifications(auth.getName());
        return "redirect:/notifications";
    }

    @PostMapping("/registrations/{id}/cancel")
    public String cancel(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        try {
            regService.cancel(auth.getName(), id);
            ra.addFlashAttribute("msg", "Registration cancelled.");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/my-registrations";
    }
}