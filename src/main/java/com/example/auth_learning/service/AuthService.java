package com.example.auth_learning.service;

import com.example.auth_learning.dto.*;
import com.example.auth_learning.entity.*;
import com.example.auth_learning.repository.UserRepository;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final OtpService otpService;

    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }

    public void requestSignupOtp(
            SignupRequest request,
            HttpSession session
    ) {

        String email = normalizeEmail(request.email());

        if (request.name() == null ||
                request.name().isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }

        if (request.role() != Role.CLIENT &&
                request.role() != Role.EDITOR) {
            throw new IllegalArgumentException("Invalid role");
        }

        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException(
                    "Email already registered"
            );
        }

        otpService.sendOtp(email, OtpPurpose.SIGNUP);

        // Keep pending registration details on the server
        session.setAttribute("signupEmail", email);
        session.setAttribute("signupName", request.name().trim());
        session.setAttribute("signupRole", request.role());
    }

    public User verifySignupOtp(
            VerifyOtpRequest request,
            HttpSession session
    ) {

        String email = normalizeEmail(request.email());

        String pendingEmail =
                (String) session.getAttribute("signupEmail");

        if (!email.equals(pendingEmail)) {
            throw new IllegalArgumentException(
                    "No matching signup request"
            );
        }

        if (!otpService.verifyOtp(
        email,
        request.otp(),
        OtpPurpose.SIGNUP
)) {
            throw new IllegalArgumentException(
                    "Invalid or expired OTP"
            );
        }

        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException(
                    "Email already registered"
            );
        }

        User user = User.builder()
                .name((String) session.getAttribute("signupName"))
                .email(email)
                .role((Role) session.getAttribute("signupRole"))
                .build();

        User savedUser = userRepository.save(user);

        session.removeAttribute("signupEmail");
        session.removeAttribute("signupName");
        session.removeAttribute("signupRole");

        return savedUser;
    }

    public void requestLoginOtp(OtpRequest request) {

        String email = normalizeEmail(request.email());

        if (userRepository.findByEmail(email).isEmpty()) {
            throw new IllegalArgumentException(
                    "Account not found"
            );
        }

        otpService.sendOtp(email, OtpPurpose.LOGIN);
    }

    public User verifyLoginOtp(VerifyOtpRequest request) {

        String email = normalizeEmail(request.email());

        if (!otpService.verifyOtp(
        email,
        request.otp(),
        OtpPurpose.LOGIN
)) {
            throw new IllegalArgumentException(
                    "Invalid or expired OTP"
            );
        }

        return userRepository.findByEmail(email)
                .orElseThrow();
    }
}