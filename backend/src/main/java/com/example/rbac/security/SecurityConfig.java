package com.example.rbac.security;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.List;

/**
 * Demo profile security: static frontend is public, the API requires an
 * authenticated principal, and authorization is enforced per-method with
 * @PreAuthorize. Hiding buttons in the frontend is presentation;
 * this chain plus method security is the actual control.
 */
@Configuration
@Profile("demo")
@EnableMethodSecurity
@EnableConfigurationProperties(RbacProperties.class)
public class SecurityConfig {

    @Bean
    SecurityFilterChain demoFilterChain(HttpSecurity http,
                                        ObjectProvider<DemoAuthenticationFilter> demoFilter)
            throws Exception {
        http
                .cors(cors -> cors.configurationSource(request -> {
                    var config = new org.springframework.web.cors.CorsConfiguration();
                    config.setAllowedOrigins(List.of("http://localhost:5173"));
                    config.setAllowedMethods(List.of("GET", "POST", "OPTIONS"));
                    config.setAllowedHeaders(List.of("*"));
                    return config;
                }))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex.authenticationEntryPoint(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/index.html", "/assets/**",
                                "/api/demo/users", "/favicon.ico").permitAll()
                        .anyRequest().authenticated());
        demoFilter.ifAvailable(filter -> http.addFilterBefore(
                filter, UsernamePasswordAuthenticationFilter.class));
        return http.build();
    }
}
