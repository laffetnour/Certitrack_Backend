package com.example.projetcertitrack.backend.config;


import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.*;

import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@RequiredArgsConstructor
@EnableWebSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }



    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll()

                        .requestMatchers("/api/config/**").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()

                        .requestMatchers("/api/etablissements/**").permitAll()
                        .requestMatchers("/api/notifications/**").permitAll()



                        .requestMatchers("/api/admin/**").hasAnyRole("adminEtab","directeurEtab","adminTenant","superAdmin")
                        .requestMatchers("/api/candidat/modules/**").hasRole("Candidat")
                        .requestMatchers(HttpMethod.GET, "/api/super-admin/modules/**").hasAnyRole("superAdmin", "adminTenant")
                        .requestMatchers(HttpMethod.GET, "/api/super-admin/categories/**").hasAnyRole("superAdmin", "adminTenant")
                       // .requestMatchers(HttpMethod.GET, "/api/super-admin/categories-questions/**").hasAnyRole("superAdmin", "adminTenant")
                        .requestMatchers(HttpMethod.GET,"/api/tenant-modules/**").hasAnyRole("adminTenant", "directeurEtab","Candidat","superAdmin")
                        .requestMatchers(HttpMethod.GET,"/api/session/my/**").hasAnyRole("adminTenant","Candidat","superAdmin")


                        .requestMatchers("/api/test/**").hasRole("Candidat")
                        .requestMatchers("/api/tenant-modules/**").hasAnyRole("adminTenant","directeurEtab","superAdmin")
                        .requestMatchers("/api/super-admin/**").hasRole("superAdmin")
                        .requestMatchers("/api/admin-tenant/**").hasAnyRole("adminTenant","superAdmin")
                        //.requestMatchers("/api/directeur/**").hasRole("directeurEtab")
                        .requestMatchers("/api/directeur/**").hasAnyRole("directeurEtab","adminTenant","superAdmin")
                        //.requestMatchers("/api/specialite-modules/**").hasRole("directeurEtab")
                        .requestMatchers("/api/specialite-modules/**").hasAnyRole("directeurEtab","adminTenant","superAdmin")
                        .requestMatchers("/api/sessions-inscription/**").hasRole("adminTenant")
                        .requestMatchers("/api/session/**").hasAnyRole("adminTenant","superAdmin")
                        .requestMatchers("/api/admin/gmetrix/**").hasAnyRole("adminEtab","directeurEtab","adminTenant","superAdmin")

                        .requestMatchers("/api/resultatsExamen/mes-resultats/**").hasRole("Candidat")

                        .requestMatchers("/api/resultatsExamen/**").hasAnyRole("adminEtab","directeurEtab","adminTenant","superAdmin")
                        .requestMatchers("/api/sessions-examen/**").hasAnyRole("adminEtab","directeurEtab","adminTenant","superAdmin")
                        .requestMatchers("/api/reservations/**").permitAll()
                        .requestMatchers("/api/candidat/stats-gmetrix/**").hasRole("Candidat")
                        .requestMatchers("/api/candidat/modules/inscriptions/**").hasAnyRole("Candidat", "CANDIDAT")


                        .anyRequest().authenticated()
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        configuration.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}