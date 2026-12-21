package com.volunteerhub.controller;

import com.volunteerhub.model.Category;
import com.volunteerhub.model.Event;
import com.volunteerhub.model.Registration;
import com.volunteerhub.service.AttendanceService;
import com.volunteerhub.service.CategoryService;
import com.volunteerhub.service.EventService;
import com.volunteerhub.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/events")
public class AdminController {
    private final EventService eventService;
    private final CategoryService categoryService;
    private final AttendanceService attendanceService;
    private final RegistrationService regService;

    public AdminController(EventService eventService, CategoryService categoryService,
                           AttendanceService attendanceService, RegistrationService regService) {
        this.regService = regService;
        this.eventService = eventService; this.categoryService = categoryService;
        this.attendanceService = attendanceService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("events", eventService.findAll());
        return "admin/events";
    }

    @GetMapping("/new")
    public String addForm(Model model) {
        Event e = new Event();
        e.setCategory(new Category());
        model.addAttribute("event", e);
        model.addAttribute("categories", categoryService.findAll());
        return "admin/event-form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("event", eventService.get(id));
        model.addAttribute("categories", categoryService.findAll());
        return "admin/event-form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Event event, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            return "admin/event-form";
        }
        eventService.save(event);
        return "redirect:/admin/events";
    }

    @GetMapping("/{id}/volunteers")
    public String volunteers(@PathVariable Long id, Model model) {
        model.addAttribute("event", eventService.get(id));
        return "admin/volunteers";
    }

    @PostMapping("/{eventId}/volunteers/{regId}/attendance")
    public String markAttendance(@PathVariable Long eventId, @PathVariable Long regId,
                                 @RequestParam(defaultValue = "false") boolean attended,
                                 @RequestParam(defaultValue = "0") int hours,
                                 RedirectAttributes ra) {
        try {
            Registration r = attendanceService.mark(regId, attended, hours);
            ra.addFlashAttribute("msg", "Attendance saved for " + r.getUser().getName());
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/events/" + eventId + "/volunteers";
    }

    @PostMapping("/{eventId}/volunteers/{regId}/decision")
    public String decide(@PathVariable Long eventId, @PathVariable Long regId,
                         @RequestParam String status, RedirectAttributes ra) {
        try {
            regService.decide(eventId, regId, status);
            ra.addFlashAttribute("msg", "Request " + status.toLowerCase() + ". Volunteer notified.");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/events/" + eventId + "/volunteers";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        eventService.delete(id);
        return "redirect:/admin/events";
    }
}