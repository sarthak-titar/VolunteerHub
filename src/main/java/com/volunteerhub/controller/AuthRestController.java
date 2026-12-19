package com.volunteerhub.controller;

import com.volunteerhub.model.User;
import com.volunteerhub.security.JwtUtil;
import com.volunteerhub.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthRestController {
    private final AuthService authService;
    private final JwtUtil jwtUtil;

    public AuthRestController(AuthService authService, JwtUtil jwtUtil) {
        this.authService = authService; this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        try {
            User u = authService.login(body.get("email"), body.get("password"));
            return ResponseEntity.ok(Map.of("token", jwtUtil.generate(u.getEmail(), u.getRole()),
                                            "role", u.getRole()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }
}