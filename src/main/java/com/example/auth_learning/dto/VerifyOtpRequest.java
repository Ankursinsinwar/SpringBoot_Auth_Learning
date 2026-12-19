package com.example.auth_learning.dto;

public record VerifyOtpRequest(
        String email,
        String otp
) {}