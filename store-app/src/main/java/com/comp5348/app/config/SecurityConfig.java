package com.comp5348.app.config;

import com.comp5348.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;


@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserRepository userRepository;

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

            return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .roles("USER")
                .build();
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                // Public GET endpoints (no authentication required)
                .requestMatchers(HttpMethod.GET, "/api/products", "/api/products/**").permitAll()

                // Protected endpoints (authentication required for all HTTP methods)
                .requestMatchers("/api/orders", "/api/orders/**").authenticated()

                // Allow specific endpoints for all HTTP methods
                .requestMatchers(
                    "/api/auth/**",
                    "/delivery/status",
                    "/ping",
                    "/testUI.html",
                    "/products.json",
                    "/favicon.ico",
                    "/api/products",
                    "/api/phone",

                    //swagger
                    "/swagger-ui/**",
                    "/v3/api-docs/**",

                    "/images/**"
                ).permitAll()

                // All other requests require authentication
                .requestMatchers("/api/orders", "/api/orders/**").authenticated()

                .anyRequest().authenticated()
            )
            .httpBasic(org.springframework.security.config.Customizer.withDefaults())
            .formLogin(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.maximumSessions(1));


        return http.build();
    }
}
