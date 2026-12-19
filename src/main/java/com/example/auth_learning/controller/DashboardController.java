package com.example.auth_learning.controller;

import com.example.auth_learning.security.CustomUserDetails;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
public class DashboardController {

    @GetMapping("/admin/dashboard")
    public String adminDashboard(
            Authentication authentication){

        CustomUserDetails user =
                (CustomUserDetails)
                        authentication.getPrincipal();

        return "Welcome Admin "
                + user.getUser().getName();
    }

    @GetMapping("/editor/dashboard")
    public String editorDashboard(
            Authentication authentication){

        CustomUserDetails user =
                (CustomUserDetails)
                        authentication.getPrincipal();

        return "Welcome Editor "
                + user.getUser().getName();
    }

    @GetMapping("/client/dashboard")
    public String clientDashboard(
            Authentication authentication){

        CustomUserDetails user =
                (CustomUserDetails)
                        authentication.getPrincipal();

        return "Welcome Client "
                + user.getUser().getName();
    }
}