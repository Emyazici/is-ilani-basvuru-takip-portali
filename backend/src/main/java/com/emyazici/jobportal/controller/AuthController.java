package com.emyazici.jobportal.controller;

import com.emyazici.jobportal.dto.ApiResponse;
import com.emyazici.jobportal.dto.auth.AuthResponse;
import com.emyazici.jobportal.dto.auth.LoginRequest;
import com.emyazici.jobportal.dto.auth.RegisterRequest;
import com.emyazici.jobportal.dto.auth.UserResponse;
import com.emyazici.jobportal.service.AuthService;
import com.emyazici.jobportal.service.RefreshTokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String REFRESH_COOKIE = "refresh_token";
    // Cookie yalnız auth uçlarına gönderilir
    private static final String REFRESH_COOKIE_PATH = "/api/auth";

    private final AuthService authService;
    private final Duration refreshTokenTtl;
    private final boolean secureCookie;

    public AuthController(AuthService authService, RefreshTokenService refreshTokenService,
                          @Value("${app.cookie.secure}") boolean secureCookie) {
        this.authService = authService;
        this.refreshTokenTtl = refreshTokenService.getRefreshTokenTtl();
        this.secureCookie = secureCookie;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse user = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Kayıt başarılı", user));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request,
                                                           HttpServletRequest httpRequest) {
        AuthService.LoginResult result = authService.login(request, httpRequest.getRemoteAddr());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie(result.refreshToken(), refreshTokenTtl).toString())
                .body(ApiResponse.success("Giriş başarılı", result.response()));
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthResponse> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        return ApiResponse.success(authService.refresh(refreshToken));
    }

    // Access token gerekmez; süresi dolmuş olsa da çıkış yapılabilir
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        authService.logout(refreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie("", Duration.ZERO).toString())
                .body(ApiResponse.success("Çıkış yapıldı", null));
    }

    @GetMapping("/me")
    public ApiResponse<UserResponse> me(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success(authService.me(Long.valueOf(jwt.getSubject())));
    }

    // maxAge 0 cookie'yi tarayıcıdan siler
    private ResponseCookie refreshCookie(String value, Duration maxAge) {
        return ResponseCookie.from(REFRESH_COOKIE, value)
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Strict")
                .path(REFRESH_COOKIE_PATH)
                .maxAge(maxAge)
                .build();
    }
}
