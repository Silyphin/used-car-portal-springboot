package com.autoxpress.usedcarportal.config;

import com.autoxpress.usedcarportal.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.userdetails.User;
import java.util.Collections;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserService userService;

    public SecurityConfig(UserService userService) {
        this.userService = userService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Public routes - no authentication required
                .requestMatchers("/register", "/login", "/home", "/about", "/contact").permitAll()
                .requestMatchers("/cars", "/cars/filter", "/cars/{id}").permitAll() // Allow viewing cars
                .requestMatchers("/images/**", "/static/**", "/css/**", "/js/**", "/uploads/**").permitAll() // Static resources + uploads
                
                // Admin routes - requires ADMIN role
                .requestMatchers("/admin/**").hasRole("ADMIN")
                
                // User routes - requires authentication
                .requestMatchers("/user/**").authenticated() // Fixed: was /profile/**
                .requestMatchers("/cars/post", "/cars/{id}/edit", "/cars/{id}/deactivate", "/cars/{id}/delete").authenticated()
                
                // All other requests require authentication
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/home", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/logout", "/cars/**", "/admin/**", "/user/**")
            );
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            com.autoxpress.usedcarportal.model.User user = userService.findByUsername(username);
            if (user == null) {
                throw new UsernameNotFoundException("User not found with username: " + username);
            }
            return new User(
                user.getUsername(),
                user.getPassword(),
                Collections.singletonList(new org.springframework.security.core.authority.SimpleGrantedAuthority(user.getRole()))
            );
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}