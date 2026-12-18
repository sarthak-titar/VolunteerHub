package com.volunteerhub.controller;

import com.volunteerhub.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) { this.dashboardService = dashboardService; }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalEvents", dashboardService.totalEvents());
        model.addAttribute("totalUsers", dashboardService.totalUsers());
        model.addAttribute("totalRegistrations", dashboardService.totalRegistrations());
        model.addAttribute("avgRating", dashboardService.averageRating());
        model.addAttribute("feedbacks", dashboardService.allFeedback());
        return "admin/dashboard";
    }
}