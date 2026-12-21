package com.volunteerhub.controller;

import com.volunteerhub.service.AuthService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileController {
    private final AuthService authService;

    public ProfileController(AuthService authService) { this.authService = authService; }

    @GetMapping("/profile")
    public String page(Authentication auth, Model model) {
        model.addAttribute("user", authService.getByEmail(auth.getName()));
        return "profile";
    }

    @PostMapping("/profile")
    public String update(@RequestParam String name,
                         @RequestParam(defaultValue = "") String currentPassword,
                         @RequestParam(defaultValue = "") String newPassword,
                         Authentication auth, RedirectAttributes ra) {
        try {
            authService.updateProfile(auth.getName(), name, currentPassword, newPassword);
            ra.addFlashAttribute("msg", "Profile updated.");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }
}