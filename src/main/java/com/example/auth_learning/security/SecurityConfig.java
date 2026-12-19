package com.example.auth_learning.security;

import com.example.auth_learning.service.CustomOidcUserService;
import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomOidcUserService customOidcUserService;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // Public pages
                        .requestMatchers(
                                "/",
                                "/login.html",
                                "/style.css")
                        .permitAll()

                        // Accessible to any logged-in user
                        .requestMatchers(
                                "/dashboard",
                                "/choose-role.html",
                                "/signup/select-role",
                                "/api/csrf",
                                "/dashboard.js",
                                "/logout.js")
                        .authenticated()

                        // Role-specific dashboards
                        .requestMatchers("/admin/**")
                        .hasRole("ADMIN")

                        .requestMatchers("/editor/**")
                        .hasRole("EDITOR")

                        .requestMatchers("/client/**")
                        .hasRole("CLIENT")

                        .anyRequest()
                        .authenticated())

                .oauth2Login(oauth -> oauth
                        .loginPage("/login.html")
                        .userInfoEndpoint(userInfo -> userInfo
                                .oidcUserService(customOidcUserService))
                        .defaultSuccessUrl("/dashboard", true))

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login.html?logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID"));

        return http.build();
    }
}