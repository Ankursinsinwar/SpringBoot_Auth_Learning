package com.example.auth_learning.service;

import lombok.RequiredArgsConstructor;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public void sendOtp(String email, String otp) {

        SimpleMailMessage message =
                new SimpleMailMessage();

        message.setFrom(senderEmail);

        message.setTo(email);

        message.setSubject(
                "Your Auth Learning Verification Code"
        );

        message.setText(
                "Your verification code is: " + otp
                + "\n\nThis code expires in 5 minutes."
                + "\n\nIf you did not request it, ignore this email."
        );

        mailSender.send(message);
    }
}