package com.emyazici.jobportal.service;

import com.emyazici.jobportal.dto.auth.AuthResponse;
import com.emyazici.jobportal.dto.auth.LoginRequest;
import com.emyazici.jobportal.dto.auth.RegisterRequest;
import com.emyazici.jobportal.dto.auth.UserResponse;
import com.emyazici.jobportal.entity.Role;
import com.emyazici.jobportal.entity.User;
import com.emyazici.jobportal.exception.BadRequestException;
import com.emyazici.jobportal.exception.ConflictException;
import com.emyazici.jobportal.exception.ForbiddenException;
import com.emyazici.jobportal.exception.TooManyRequestsException;
import com.emyazici.jobportal.exception.UnauthorizedException;
import com.emyazici.jobportal.repository.UserRepository;
import com.emyazici.jobportal.security.JwtService;
import com.emyazici.jobportal.security.LoginAttemptService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthService {

    private static final int BCRYPT_MAX_BYTES = 72;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final LoginAttemptService loginAttemptService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService,
                       RefreshTokenService refreshTokenService, LoginAttemptService loginAttemptService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.loginAttemptService = loginAttemptService;
    }

    // Controller access token'ı gövdeye, refresh token'ı cookie'ye yazar
    public record LoginResult(AuthResponse response, String refreshToken) {
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (request.role() == Role.ADMIN) {
            throw new BadRequestException("Bu rolle kayıt olunamaz");
        }
        if (request.password().getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new BadRequestException("Şifre çok uzun");
        }

        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Bu e-posta zaten kayıtlı");
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setRole(request.role());
        return UserResponse.from(userRepository.save(user));
    }

    public LoginResult login(LoginRequest request, String clientIp) {
        String email = normalizeEmail(request.email());
        String attemptKey = email + "|" + clientIp;
        if (loginAttemptService.isBlocked(attemptKey)) {
            throw new TooManyRequestsException("Çok fazla hatalı deneme. 15 dakika sonra tekrar deneyin");
        }

        try {
            authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(email, request.password()));
        } catch (AuthenticationException e) {
            loginAttemptService.loginFailed(attemptKey);
            // E-posta yok ile şifre yanlış aynı yanıtı verir; kayıtlı e-postalar dışarıdan öğrenilemez
            throw new UnauthorizedException("E-posta veya şifre hatalı");
        }
        loginAttemptService.loginSucceeded(attemptKey);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("E-posta veya şifre hatalı"));
        // Şifre doğrulandıktan sonra bakılır: yanlış şifreyle hesabın engelli olduğu öğrenilemez.
        // (UserDetails.disabled kullanılsaydı Spring bunu şifreden önce kontrol ederdi.)
        if (!user.isEnabled()) {
            throw new ForbiddenException("Hesabınız engellendi");
        }
        String refreshToken = refreshTokenService.create(user);
        return new LoginResult(toAuthResponse(user), refreshToken);
    }

    // Rotation yok: refresh token aynı kalır, yalnız yeni access token üretilir
    public AuthResponse refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new UnauthorizedException("Oturum bulunamadı");
        }
        return toAuthResponse(refreshTokenService.validate(refreshToken));
    }

    public void logout(String refreshToken) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            refreshTokenService.revoke(refreshToken);
        }
    }

    @Transactional(readOnly = true)
    public UserResponse me(Long userId) {
        return userRepository.findById(userId)
                .map(UserResponse::from)
                .orElseThrow(() -> new UnauthorizedException("Kullanıcı bulunamadı"));
    }

    private AuthResponse toAuthResponse(User user) {
        return new AuthResponse(jwtService.createAccessToken(user), UserResponse.from(user));
    }

    // Locale.ROOT: Türkçe yerel ayarda "I" harfinin "ı" olmasını önler
    static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
