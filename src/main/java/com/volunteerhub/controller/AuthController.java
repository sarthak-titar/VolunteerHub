package com.volunteerhub.controller;
import com.volunteerhub.model.SignupForm;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

import com.volunteerhub.model.User;
import com.volunteerhub.security.JwtUtil;
import com.volunteerhub.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {
    private final AuthService authService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthService authService, JwtUtil jwtUtil) {
        this.authService = authService; this.jwtUtil = jwtUtil;
    }

    @GetMapping("/login")
    public String loginPage() { return "login"; }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpServletResponse response, Model model) {
        try {
            User user = authService.login(email, password);
            String token = jwtUtil.generate(user.getEmail(), user.getRole());
            ResponseCookie cookie = ResponseCookie.from("jwt", token)
                    .httpOnly(true).path("/").maxAge(3600).sameSite("Strict").build();
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            // keep your existing admin redirect here (/admin/events or /admin/dashboard)
            return user.getRole().equals("ADMIN") ? "redirect:/admin/events" : "redirect:/events";
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }

    @GetMapping("/signup")
    public String signupPage(Model model) {
        model.addAttribute("form", new SignupForm());
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute("form") SignupForm form,
                         BindingResult result, Model model) {
        if (!java.util.Objects.equals(form.getPassword(), form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "password.mismatch", "Passwords do not match");
        }
        if (result.hasErrors()) {
            return "signup";
        }
        try {
            authService.signup(form.getName(), form.getEmail(), form.getPassword());
            return "redirect:/login";
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return "signup";
        }
    }
}