package com.emyazici.jobportal.service;

import com.emyazici.jobportal.entity.RefreshToken;
import com.emyazici.jobportal.entity.User;
import com.emyazici.jobportal.exception.UnauthorizedException;
import com.emyazici.jobportal.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

// Cookie'ye token'ın kendisi, veritabanına SHA-256 hash'i yazılır.
// BCrypt kullanılmaz: aynı değerden her seferinde farklı hash ürettiği için token ile arama yapılamaz.
@Service
public class RefreshTokenService {

    private static final int TOKEN_BYTES = 32;

    private final RefreshTokenRepository refreshTokenRepository;
    private final Duration refreshTokenTtl;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
                               @Value("${app.jwt.refresh-token-ttl}") Duration refreshTokenTtl) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenTtl = refreshTokenTtl;
    }

    // Kullanıcı başına tek kayıt: tekrar girişte mevcut satır güncellenir
    @Transactional
    public String create(User user) {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        RefreshToken refreshToken = refreshTokenRepository.findByUserId(user.getId())
                .orElseGet(RefreshToken::new);
        refreshToken.setUser(user);
        refreshToken.setToken(hash(token));
        refreshToken.setExpiryDate(Instant.now().plus(refreshTokenTtl));
        refreshToken.setRevoked(false);
        refreshTokenRepository.save(refreshToken);
        return token;
    }

    // Kayıt var mı, iptal edilmiş mi, süresi dolmuş mu, kullanıcı engelli mi
    @Transactional(readOnly = true)
    public User validate(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(hash(token))
                .filter(rt -> !rt.isRevoked())
                .filter(rt -> rt.getExpiryDate().isAfter(Instant.now()))
                .orElseThrow(() -> new UnauthorizedException("Oturum geçersiz, tekrar giriş yapın"));
        User user = refreshToken.getUser(); // LAZY ilişki transaction içinde yüklenir
        if (!user.isEnabled()) {
            throw new UnauthorizedException("Oturum geçersiz, tekrar giriş yapın");
        }
        return user;
    }

    @Transactional
    public void revoke(String token) {
        refreshTokenRepository.findByToken(hash(token))
                .ifPresent(rt -> rt.setRevoked(true));
    }

    // Yönetici kullanıcıyı engellediğinde oturum yenilenemesin (kullanıcı başına tek token)
    @Transactional
    public void revokeAllOf(Long userId) {
        refreshTokenRepository.findByUserId(userId)
                .ifPresent(rt -> rt.setRevoked(true));
    }

    public Duration getRefreshTokenTtl() {
        return refreshTokenTtl;
    }

    private static String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
