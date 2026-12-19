package com.example.auth_learning.dto;

import com.example.auth_learning.entity.Role;

public record SignupRequest(
        String name,
        String email,
        Role role
) {}