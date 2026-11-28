package com.emyazici.jobportal.config;

import com.emyazici.jobportal.entity.Role;
import com.emyazici.jobportal.entity.User;
import com.emyazici.jobportal.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

// Kayıt ile ADMIN olunamadığı için ilk yönetici açılışta oluşturulur.
// Şifre yerelde application-local.properties'ten, canlıda ADMIN_PASSWORD ortam değişkeninden gelir.
@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public AdminInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder,
                            @Value("${app.admin.email}") String email,
                            @Value("${app.admin.password}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.existsByRole(Role.ADMIN)) {
            return;
        }
        if (password.isBlank()) {
            log.warn("Yönetici yok ve app.admin.password tanımlı değil; yönetici oluşturulmadı");
            return;
        }
        int bytes = password.getBytes(StandardCharsets.UTF_8).length;
        if (password.length() < 8 || bytes > 72) {
            throw new IllegalStateException("app.admin.password 8 karakter ile 72 bayt arasında olmalıdır");
        }

        User admin = new User();
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setFullName("Yönetici");
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);
        log.info("İlk yönetici oluşturuldu: {}", email);
    }
}
