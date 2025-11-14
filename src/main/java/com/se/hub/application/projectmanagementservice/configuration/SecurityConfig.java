package com.se.hub.application.projectmanagementservice.configuration;

import com.se.hub.application.projectmanagementservice.configuration.jwt.CustomUserDetailsService;
import com.se.hub.application.projectmanagementservice.configuration.jwt.FtesTokenService;
import com.se.hub.application.projectmanagementservice.configuration.jwt.JwtRequestFilter;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.FtesProfileService;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.RoleRepository;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final FtesTokenService ftesTokenService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final EntityManager entityManager;
    private final PlatformTransactionManager transactionManager;
    private final FtesProfileService ftesProfileService;

    private static final String[] PUBLIC_ENDPOINTS = {
            "/profiles/create/**", "/webhook/payment", "/api/webhook/payment", "/api/code-grader/**", "/api/exams/*/submit", "/api/chat/academic-advisor/**",
            "/ws/**" // WebSocket endpoint
    };

    private static final String[] GET_PUBLIC_ENDPOINTS = {
            "/blogs/**", "/api/blogs/**", "/profiles/**", "/banner/**","/api/product/**","/api/gemini/**","/api/exams/**","/api/practical-exams/**","/api/documents/**","/api/lessons/**", "/api/comments", "/api/comments/**", "/api/categories", "/api/categories/**", "/api/search", "/api/subject-codes/**"
    };
    

    private static final String[] WHITELIST_ENDPOINTS = {
            "/v3/api-docs",
            "/v3/api-docs/**",
            "/swagger-ui.html",
            "/swagger-ui/**",
            "/swagger-resources/**",
            "/webjars/**"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Create filter directly here to avoid Spring proxy issues
        // This prevents CGLIB proxy from resetting the logger field
        JwtRequestFilter jwtRequestFilter = new JwtRequestFilter(
                userDetailsService, 
                ftesTokenService, 
                userRepository, 
                roleRepository,
                entityManager,
                transactionManager,
                ftesProfileService
        );
        
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(WHITELIST_ENDPOINTS).permitAll()
                        .requestMatchers(PUBLIC_ENDPOINTS).permitAll()
                        .requestMatchers(HttpMethod.GET, GET_PUBLIC_ENDPOINTS).permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // Allow CORS preflight requests
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        // Allow specific origins - using patterns for flexibility
        corsConfiguration.setAllowedOriginPatterns(Arrays.asList(
            "https://sehub.ftes.vn",
            "https://apisehub.ftes.vn",  // For Swagger UI on production
            "http://localhost:*",  // For local development (all ports)
            "http://127.0.0.1:*"   // For local development (all ports)
        ));
        corsConfiguration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH", "HEAD"));
        corsConfiguration.setAllowedHeaders(Arrays.asList("*"));
        corsConfiguration.setExposedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Total-Count"));
        corsConfiguration.setAllowCredentials(true);
        corsConfiguration.setMaxAge(3600L); // Cache preflight request for 1 hour
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfiguration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}