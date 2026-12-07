package com.escola.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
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
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Accept", "X-Requested-With", "Origin"));
        configuration.setExposedHeaders(List.of("Authorization", "Content-Disposition"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                
                // Endpoints de Administrador
                .requestMatchers("/api/usuarios/**").hasAnyRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.POST, "/api/setores/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.PUT, "/api/setores/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.DELETE, "/api/setores/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.POST, "/api/professores/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.PUT, "/api/professores/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.DELETE, "/api/professores/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.POST, "/api/manuais/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.PUT, "/api/manuais/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.DELETE, "/api/manuais/**").hasRole("ADMINISTRADOR")

                // Visualizacao de aviso aberta para professores autenticados
                .requestMatchers(HttpMethod.POST, "/api/avisos/*/visualizar").hasAnyRole("PROFESSOR", "DIRETORA", "ADMINISTRADOR")

                // Endpoints da Diretora
                .requestMatchers(HttpMethod.POST, "/api/avisos/**").hasAnyRole("DIRETORA", "ADMINISTRADOR")
                .requestMatchers(HttpMethod.PUT, "/api/avisos/**").hasAnyRole("DIRETORA", "ADMINISTRADOR")
                .requestMatchers(HttpMethod.DELETE, "/api/avisos/**").hasAnyRole("DIRETORA", "ADMINISTRADOR")
                .requestMatchers("/api/avisos/{id}/leitura").hasAnyRole("DIRETORA", "ADMINISTRADOR")
                .requestMatchers(HttpMethod.POST, "/api/solicitacoes-relatorios/**").hasAnyRole("DIRETORA", "ADMINISTRADOR")
                .requestMatchers("/api/atestados/{id}/decisao").hasAnyRole("DIRETORA", "ADMINISTRADOR")
                .requestMatchers("/api/folgas/{id}/decisao").hasAnyRole("DIRETORA", "ADMINISTRADOR")

                // Demais rotas autenticadas
                .anyRequest().authenticated()
            );

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
