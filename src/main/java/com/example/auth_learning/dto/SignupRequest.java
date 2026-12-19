package com.example.auth_learning.dto;

import com.example.auth_learning.entity.Role;
import lombok.Data;

@Data
public class SignupRequest {

    private String name;
    private String email;
    private String password;
    private Role role;
}