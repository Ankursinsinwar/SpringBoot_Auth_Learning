package com.example.auth_learning.controller;

import com.example.auth_learning.entity.User;
import com.example.auth_learning.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import org.springframework.stereotype.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final UserRepository userRepository;

    @GetMapping("/dashboard")
public String dashboard(
        @AuthenticationPrincipal OidcUser principal
) {

    User user = getUser(principal);

    if (!user.isRegistrationComplete()) {
        return "redirect:/choose-role.html";
    }

    return switch (user.getRole()) {

        case ADMIN -> "redirect:/admin/dashboard.html";

        case EDITOR -> "redirect:/editor/dashboard.html";

        case CLIENT -> "redirect:/client/dashboard.html";
    };
}

    @GetMapping("/admin/dashboard")
    @ResponseBody
    public String adminDashboard(
            @AuthenticationPrincipal OidcUser principal
    ) {

        return "Welcome Admin "
                + getUser(principal).getName();
    }

    @GetMapping("/editor/dashboard")
@ResponseBody
public String editorDashboard(
        @AuthenticationPrincipal OidcUser principal
) {

    User user = getUser(principal);

    if (!user.isRegistrationComplete()) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Complete registration first"
        );
    }

    return "Welcome Editor " + user.getName();
}

    @GetMapping("/client/dashboard")
    @ResponseBody
    public String clientDashboard(
            @AuthenticationPrincipal OidcUser principal
    ) {

        User user = getUser(principal);

    if (!user.isRegistrationComplete()) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Complete registration first"
        );
    }

        return "Welcome Client "
                + user.getName();
    }

    private User getUser(OidcUser principal) {

        return userRepository
                .findByGoogleId(principal.getSubject())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "User not found"
                        )
                );
    }
}