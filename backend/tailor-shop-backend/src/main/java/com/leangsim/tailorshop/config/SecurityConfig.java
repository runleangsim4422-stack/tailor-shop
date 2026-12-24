package com.leangsim.tailorshop.config;

import com.leangsim.tailorshop.security.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.core.userdetails.UserDetailsService;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    private final UserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                // Enable CORS
                .cors(cors ->
                        cors.configurationSource(corsConfigurationSource())
                )

                // Stateless Session
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // Authorization Rules
                .authorizeHttpRequests(auth -> auth

                        // Allow CORS Preflight Requests
                        .requestMatchers(
                                HttpMethod.OPTIONS,
                                "/**"
                        ).permitAll()

                        // Public Authentication Endpoints
                        .requestMatchers(
                                "/api/v1/auth/**"
                        ).permitAll()

                        // Public Endpoints
                        .requestMatchers(
                                "/actuator/health",
                                "/actuator/info",
                                "/api-docs/**",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/error"
                        ).permitAll()

                        // Admin Only
                        .requestMatchers(
                                "/api/v1/users/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                "/api/v1/sellers/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                "/api/v1/roles/**"
                        ).hasRole("ADMIN")

                        // User Only
                        .requestMatchers(
                                "/api/v1/my/**"
                        ).hasRole("USER")

                        // Delete Orders: Admin and Manager
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/v1/orders/**"
                        ).hasAnyRole("ADMIN", "MANAGER")

                        // Staff Only
                        .requestMatchers(
                                "/api/v1/orders/**",
                                "/api/v1/customers/**",
                                "/api/v1/measurements/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "SELLER",
                                "MANAGER",
                                "TAILOR",
                                "CASHIER"
                        )

                        // All Other Requests Require Authentication
                        .anyRequest().authenticated()
                )

                .authenticationProvider(authenticationProvider())

                // JWT Authentication Filter
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider authProvider =
                new DaoAuthenticationProvider();

        authProvider.setUserDetailsService(userDetailsService);

        authProvider.setPasswordEncoder(passwordEncoder());

        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config
    ) throws Exception {

        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    // CORS Configuration
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        // Allowed Origins
        configuration.setAllowedOrigins(
                Arrays.asList(
                        // Local Development
                        "http://localhost:5173",
                        "http://127.0.0.1:5173",

                        // Production - Render Frontend
                        "https://tailor-shop-admin.onrender.com"
                )
        );

        // Allowed HTTP Methods
        configuration.setAllowedMethods(
                Arrays.asList(
                        "GET",
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                )
        );

        // Allowed Headers
        configuration.setAllowedHeaders(
                List.of("*")
        );

        // Expose Authorization Header
        configuration.setExposedHeaders(
                List.of("Authorization")
        );

        // Allow Credentials
        configuration.setAllowCredentials(true);

        // Cache Preflight Response
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration
        );

        return source;
    }
}
