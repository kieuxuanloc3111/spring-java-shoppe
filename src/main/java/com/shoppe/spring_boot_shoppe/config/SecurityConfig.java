package com.shoppe.spring_boot_shoppe.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())                    // tắt CSRF
            .cors(cors -> cors.configurationSource(request -> {
                // Sử dụng CORS config đã có
                return new org.springframework.web.cors.CorsConfiguration().applyPermitDefaultValues();
            }))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/**").permitAll()      // cho phép tất cả API (login, register, product...)
                .requestMatchers("/upload/**").permitAll()   // cho phép xem ảnh
                .anyRequest().authenticated()
            );

        return http.build();
    }
}