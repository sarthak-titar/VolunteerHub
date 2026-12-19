package com.volunteerhub.security;
import org.springframework.http.HttpMethod;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtUtil jwtUtil) throws Exception {
        http
            .csrf(csrf -> csrf.disable())   // JWT cookie is SameSite=Strict (see AuthController)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
            	    .requestMatchers("/login", "/signup", "/error", "/api/login", "/css/**").permitAll()
            	    .requestMatchers("/admin/**").hasRole("ADMIN")
            	    .requestMatchers("/events", "/events/**", "/my-registrations", "/registrations/**", "/notifications", "/notifications/**").hasRole("USER")
            	    .requestMatchers(HttpMethod.POST, "/api/events/**").hasRole("ADMIN")
            	    .requestMatchers(HttpMethod.PUT, "/api/events/**").hasRole("ADMIN")
            	    .requestMatchers(HttpMethod.DELETE, "/api/events/**").hasRole("ADMIN")
            	    .anyRequest().authenticated())
            	.addFilterBefore(new JwtFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class)
            	.exceptionHandling(e -> e.authenticationEntryPoint((req, res, ex) -> {
            	    if (req.getRequestURI().startsWith("/api")) res.sendError(401, "Unauthorized");   // API gets 401
            	    else res.sendRedirect("/login");                                                    // website redirects
            	}))
            .logout(l -> l.logoutUrl("/logout").deleteCookies("jwt").logoutSuccessUrl("/login"));
        return http.build();
    }
}
