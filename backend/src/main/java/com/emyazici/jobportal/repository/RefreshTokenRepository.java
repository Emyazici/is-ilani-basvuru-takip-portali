package com.emyazici.jobportal.repository;

import com.emyazici.jobportal.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    // token kolonunda token'ın SHA-256 hash'i durur
    Optional<RefreshToken> findByToken(String tokenHash);

    Optional<RefreshToken> findByUserId(Long userId);
}
