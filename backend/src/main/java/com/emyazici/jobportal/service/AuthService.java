package com.emyazici.jobportal.service;

import com.emyazici.jobportal.dto.auth.RegisterRequest;
import com.emyazici.jobportal.dto.auth.UserResponse;
import com.emyazici.jobportal.entity.Role;
import com.emyazici.jobportal.entity.User;
import com.emyazici.jobportal.exception.BadRequestException;
import com.emyazici.jobportal.exception.ConflictException;
import com.emyazici.jobportal.repository.UserRepository;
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

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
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

    // Locale.ROOT: Türkçe yerel ayarda "I" harfinin "ı" olmasını önler
    static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
