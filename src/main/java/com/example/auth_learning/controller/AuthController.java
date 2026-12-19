package com.example.auth_learning.controller;

import com.example.auth_learning.dto.*;
import com.example.auth_learning.entity.User;
import com.example.auth_learning.service.AuthService;
import com.example.auth_learning.service.CustomUserDetailsService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CustomUserDetailsService userDetailsService;

    @PostMapping("/signup/request-otp")
    public ResponseEntity<String> requestSignupOtp(
            @RequestBody SignupRequest request,
            HttpSession session
    ) {

        authService.requestSignupOtp(request, session);

        return ResponseEntity.ok("OTP sent");
    }

    @PostMapping("/signup/verify-otp")
    public ResponseEntity<String> verifySignupOtp(
            @RequestBody VerifyOtpRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {

        User user = authService.verifySignupOtp(
                request,
                httpRequest.getSession()
        );

        authenticateUser(user, httpRequest, httpResponse);

        return ResponseEntity.ok("Registration successful");
    }

    @PostMapping("/login/request-otp")
    public ResponseEntity<String> requestLoginOtp(
            @RequestBody OtpRequest request
    ) {

        authService.requestLoginOtp(request);

        return ResponseEntity.ok("OTP sent");
    }

    @PostMapping("/login/verify-otp")
    public ResponseEntity<String> verifyLoginOtp(
            @RequestBody VerifyOtpRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {

        User user = authService.verifyLoginOtp(request);

        authenticateUser(user, httpRequest, httpResponse);

        return ResponseEntity.ok("Login successful");
    }

    private void authenticateUser(
            User user,
            HttpServletRequest request,
            HttpServletResponse response
    ) {

        UserDetails details = userDetailsService
                .loadUserByUsername(user.getEmail());

        var authentication =
                new UsernamePasswordAuthenticationToken(
                        details,
                        null,
                        details.getAuthorities()
                );

        // Rotate the session identifier after authentication
        new ChangeSessionIdAuthenticationStrategy()
                .onAuthentication(authentication, request, response);

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);

        new HttpSessionSecurityContextRepository()
                .saveContext(context, request, response);
    }
}