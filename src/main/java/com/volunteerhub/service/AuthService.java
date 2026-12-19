package com.volunteerhub.service;

import com.volunteerhub.model.User;
import com.volunteerhub.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public AuthService(UserRepository users, PasswordEncoder encoder) {
        this.users = users; this.encoder = encoder;
    }

    public User login(String email, String password) {
        User user = users.findByEmail(email).orElse(null);
        if (user == null || !encoder.matches(password, user.getPassword()))
            throw new IllegalStateException("Invalid email or password");
        return user;
    }

    public void signup(String name, String email, String password) {
        if (users.findByEmail(email).isPresent())
            throw new IllegalStateException("Email already registered");
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(encoder.encode(password));
        u.setRole("USER");
        users.save(u);
    }

    public User getByEmail(String email) {
        return users.findByEmail(email).orElseThrow();
    }

    public void updateProfile(String email, String name, String currentPassword, String newPassword) {
        User me = getByEmail(email);
        me.setName(name);
        if (!newPassword.isBlank()) {
            if (!encoder.matches(currentPassword, me.getPassword()))
                throw new IllegalStateException("Current password is wrong.");
            me.setPassword(encoder.encode(newPassword));
            if (newPassword.length() < 6)
                throw new IllegalStateException("New password must be at least 6 characters.");
        }
        users.save(me);
    }
}