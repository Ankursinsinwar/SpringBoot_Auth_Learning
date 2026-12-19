package com.example.auth_learning.service;
import com.example.auth_learning.dto.LoginRequest;
import com.example.auth_learning.dto.SignupRequest;
import com.example.auth_learning.entity.Role;
import com.example.auth_learning.entity.User;
import com.example.auth_learning.repository.UserRepository;
import com.example.auth_learning.security.JwtService;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.Locale;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    

    public String signup(SignupRequest request) {

        // 1. Validate input
        if (request.getName() == null ||
            request.getName().isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }

        if (request.getEmail() == null ||
            request.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (request.getPassword() == null ||
            request.getPassword().length() < 8) {
            throw new IllegalArgumentException(
                    "Password must be at least 8 characters"
            );
        }

        // 2. Validate selected role
        Role role = request.getRole();

        if (role != Role.CLIENT && role != Role.EDITOR) {
            throw new IllegalArgumentException(
                    "Only CLIENT or EDITOR registration is allowed"
            );
        }

        // 3. Normalize email
        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // 4. Check duplicate email
        if (repository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException(
                    "Email already registered"
            );
        }

        // 5. Create user
        User user = User.builder()
                .name(request.getName().trim())
                .email(email)
                .password(passwordEncoder.encode(
                        request.getPassword()
                ))
                .role(role)
                .build();

        // 6. Save user
        repository.save(user);

        return "User registered successfully as " + role;
    }

    public String login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user = repository
                .findByEmail(request.getEmail())
                .orElseThrow();

        return jwtService.generateToken(user);
    }
}