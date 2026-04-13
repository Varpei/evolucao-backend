package com.barbearia;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/login", "/auth/registro").permitAll()
                .requestMatchers("/auth/**").permitAll()
                .requestMatchers("/api/whatsapp/webhook/**").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/barbeiros").authenticated()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/agendamentos/meus-cortes").hasRole("CLIENTE")
                .requestMatchers(HttpMethod.PATCH, "/agendamentos/*/confirmar").hasAnyRole("CLIENTE", "ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/agendamentos/*/cancelar").hasAnyRole("BARBEIRO", "ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/agendamentos/*").hasAnyRole("BARBEIRO", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/agendamentos").hasRole("CLIENTE")
                .requestMatchers(HttpMethod.GET, "/servicos").authenticated()
                .requestMatchers("/servicos/**").hasAnyRole("ADMIN", "BARBEIRO")
                .anyRequest().authenticated()
            )
            .headers(headers -> headers.frameOptions(fo -> fo.disable()))
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
