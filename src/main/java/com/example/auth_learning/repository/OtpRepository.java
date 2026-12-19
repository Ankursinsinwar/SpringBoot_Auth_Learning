package com.example.auth_learning.repository;

import com.example.auth_learning.entity.OtpVerification;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OtpRepository
        extends JpaRepository<OtpVerification, Long> {

    Optional<OtpVerification> findByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT o
        FROM OtpVerification o
        WHERE o.email = :email
    """)
    Optional<OtpVerification> findByEmailForUpdate(
            @Param("email") String email
    );
}