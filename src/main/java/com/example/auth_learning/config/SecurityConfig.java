package com.example.auth_learning.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth

                // Public webpages
                .requestMatchers(
                        "/",
                        "/index.html",
                        "/signup.html",
                        "/login.html",
                        "/verify.html",
                        "/style.css",
                        "/app.js",
                        "/api/csrf"
                ).permitAll()

                // Current authenticated user
                .requestMatchers("/auth/me")
                .authenticated()

                // OTP authentication endpoints
                .requestMatchers(
                        "/auth/signup/request-otp",
                        "/auth/signup/verify-otp",
                        "/auth/login/request-otp",
                        "/auth/login/verify-otp"
                ).permitAll()

                // Role-based authorization
                .requestMatchers("/admin/**")
                .hasRole("ADMIN")

                .requestMatchers("/editor/**")
                .hasRole("EDITOR")

                .requestMatchers("/client/**")
                .hasRole("CLIENT")

                // Everything else requires authentication
                .anyRequest()
                .authenticated()
            )

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login.html?logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
            );

        return http.build();
    }
}