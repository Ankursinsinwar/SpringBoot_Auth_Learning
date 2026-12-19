package com.example.auth_learning.controller;

import com.example.auth_learning.dto.*;
import com.example.auth_learning.service.AuthService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public String signup(
            @RequestBody SignupRequest request){

        return authService.signup(request);
    }

    @PostMapping("/login")
    public String login(
            @RequestBody LoginRequest request){

        return authService.login(request);
    }
}