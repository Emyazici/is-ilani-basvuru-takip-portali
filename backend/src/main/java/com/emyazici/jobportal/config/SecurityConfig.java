package com.emyazici.jobportal.config;

import com.emyazici.jobportal.security.RestAccessDeniedHandler;
import com.emyazici.jobportal.security.RestAuthenticationEntryPoint;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;
import java.util.Set;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String[] PUBLIC_AUTH_URLS = {
            "/api/auth/register", "/api/auth/login", "/api/auth/refresh", "/api/auth/logout"};

    // Girişsiz okunan API uçları (ör. Remotive ilanları)
    private static final String PUBLIC_API_PREFIX = "/api/public/";

    // React sayfaları (SpaController) ve build dosyaları. Yalnız HTML/JS döner; veri güvenliği API'de.
    // Rol kontrolünü sayfada React, veride API yapar.
    private static final String[] SPA_ROUTES = {
            "/login", "/register", "/remote-jobs",
            "/candidate", "/candidate/**",
            "/employer", "/employer/**",
            "/admin",
            "/jobs/*/apply",
            "/index.html", "/assets/**"};

    private final RestAuthenticationEntryPoint authenticationEntryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;
    private final JwtAuthenticationConverter jwtAuthenticationConverter;

    public SecurityConfig(RestAuthenticationEntryPoint authenticationEntryPoint,
                          RestAccessDeniedHandler accessDeniedHandler,
                          JwtAuthenticationConverter jwtAuthenticationConverter) {
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
        this.jwtAuthenticationConverter = jwtAuthenticationConverter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF kapalı: API Bearer token kullanır, cookie'li auth uçları SameSite=Strict,
                // Thymeleaf sayfaları yalnız okuma yapar
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> {})
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .logout(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // Kural sırası önemli: ilk eşleşen uygulanır
                        .requestMatchers(HttpMethod.POST, PUBLIC_AUTH_URLS).permitAll()
                        .requestMatchers(HttpMethod.GET, PUBLIC_API_PREFIX + "**").permitAll()
                        .requestMatchers("/api/candidate/**").hasRole("CANDIDATE")
                        .requestMatchers("/api/employer/**").hasRole("EMPLOYER")
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/**").authenticated()
                        // Thymeleaf sayfaları ve statik dosyalar
                        .requestMatchers(HttpMethod.GET, "/", "/jobs", "/jobs/*").permitAll()
                        // React sayfaları; /api kurallarından sonra, denyAll'dan önce
                        .requestMatchers(HttpMethod.GET, SPA_ROUTES).permitAll()
                        .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().denyAll())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .bearerTokenResolver(bearerTokenResolver())
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter))
                        // Resource server'ın kendi boş gövdeli 401/403'ü yerine bizimkiler
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler));
        return http.build();
    }

    // Açık uçlarda Authorization başlığı yok sayılır. Yoksa süresi dolmuş token, permitAll olsa bile
    // isteği 401 ile reddettirir (refresh, logout ve girişli kullanıcının açık sayfaları).
    private BearerTokenResolver bearerTokenResolver() {
        Set<String> publicUrls = Set.of(PUBLIC_AUTH_URLS);
        DefaultBearerTokenResolver defaultResolver = new DefaultBearerTokenResolver();
        return request -> {
            String uri = request.getRequestURI();
            boolean isPublic = publicUrls.contains(uri) || uri.startsWith(PUBLIC_API_PREFIX);
            return isPublic ? null : defaultResolver.resolve(request);
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Girişte e-posta/şifre kontrolü: UserDetailsService kullanıcıyı yükler, BCrypt şifreyi karşılaştırır
    @Bean
    public AuthenticationManager authenticationManager(UserDetailsService userDetailsService,
                                                       PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    // Yalnız React adresi; refresh cookie'si gidebilsin diye allowCredentials açık
    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origin}") String allowedOrigin) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(allowedOrigin));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
