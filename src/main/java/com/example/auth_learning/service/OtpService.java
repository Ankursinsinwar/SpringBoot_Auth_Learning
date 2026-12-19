package com.example.auth_learning.service;

import com.example.auth_learning.entity.OtpPurpose;
import com.example.auth_learning.entity.OtpVerification;
import com.example.auth_learning.repository.OtpRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpRepository otpRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom = new SecureRandom();

    private static final int EXPIRATION_SECONDS = 300;
    private static final int COOLDOWN_SECONDS = 60;
    private static final int MAX_ATTEMPTS = 5;

    private String generateOtp() {

        int number = secureRandom.nextInt(900000) + 100000;

        return String.valueOf(number);
    }

    @Transactional
    public void sendOtp(String email, OtpPurpose purpose) {

        Instant now = Instant.now();

        OtpVerification verification = otpRepository
                .findByEmailForUpdate(email)
                .orElse(null);

        if (verification != null
                && now.isBefore(verification.getNextRequestAt())) {

            throw new IllegalStateException(
                    "Please wait before requesting another OTP"
            );
        }

        String otp = generateOtp();

        if (verification == null) {
            verification = new OtpVerification();
            verification.setEmail(email);
        }

        verification.setOtpHash(
                passwordEncoder.encode(otp)
        );

        verification.setPurpose(purpose);

        verification.setExpiresAt(
                now.plusSeconds(EXPIRATION_SECONDS)
        );

        verification.setNextRequestAt(
                now.plusSeconds(COOLDOWN_SECONDS)
        );

        verification.setAttempts(0);

        otpRepository.save(verification);

        emailService.sendOtp(email, otp);
    }

    @Transactional
    public boolean verifyOtp(
            String email,
            String otp,
            OtpPurpose purpose
    ) {

        if (otp == null || !otp.matches("[0-9]{6}")) {
            return false;
        }

        OtpVerification verification = otpRepository
                .findByEmailForUpdate(email)
                .orElse(null);

        if (verification == null) {
            return false;
        }

        if (verification.getPurpose() != purpose) {
            return false;
        }

        if (!Instant.now().isBefore(
                verification.getExpiresAt()
        )) {

            otpRepository.delete(verification);
            return false;
        }

        if (verification.getAttempts() >= MAX_ATTEMPTS) {
            return false;
        }

        boolean matches = passwordEncoder.matches(
                otp,
                verification.getOtpHash()
        );

        if (!matches) {

            verification.setAttempts(
                    verification.getAttempts() + 1
            );

            otpRepository.save(verification);

            return false;
        }

        otpRepository.delete(verification);

        return true;
    }
}