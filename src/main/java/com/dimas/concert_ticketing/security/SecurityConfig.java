package com.dimas.concert_ticketing.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties({AppSecurityProperties.class, RateLimitProperties.class})
public class SecurityConfig {

    private static final String[] PUBLIC_ENDPOINTS = {
            "/health",
            "/api/v1/health",

            // auth public
            "/api/v1/auth/**",

            // swagger
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/swagger-ui.html",
            "/error"
    };

    @Bean
    public JwtAuthFilter jwtAuthFilter(AppSecurityProperties securityProps, JwtService jwtService) {
        return new JwtAuthFilter(securityProps, jwtService);
    }

    @Bean
    public RateLimitFilter rateLimitFilter(RateLimitProperties rateLimitProps) {
        return new RateLimitFilter(rateLimitProps);
    }

    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http,
            AppSecurityProperties securityProps,
            JwtAuthFilter jwtAuthFilter,
            RateLimitFilter rateLimitFilter
    ) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable());

        // JWT dulu, baru rate limit
        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        http.addFilterAfter(rateLimitFilter, JwtAuthFilter.class);

        // 401/403 handler
        http.exceptionHandling(ex -> ex
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                .accessDeniedHandler(new AccessDeniedHandlerImpl())
        );

        // kalau security dimatiin
        if (!securityProps.isEnabled()) {
            http.authorizeHttpRequests(a -> a.anyRequest().permitAll());
            return http.build();
        }

        http.authorizeHttpRequests(auth -> auth
                // preflight CORS
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // public endpoints
                .requestMatchers(PUBLIC_ENDPOINTS).permitAll()

                // concerts
                .requestMatchers(HttpMethod.GET, "/api/v1/concerts/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/concerts/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/v1/concerts/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/v1/concerts/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/concerts/**").hasRole("ADMIN")

                // booking rules
                .requestMatchers(HttpMethod.POST, "/api/v1/bookings").hasRole("USER")
                // ✅ FIX: jangan pakai ** di tengah, pakai *
                .requestMatchers(HttpMethod.POST, "/api/v1/bookings/*/cancel").hasRole("USER")
                .requestMatchers(HttpMethod.GET, "/api/v1/bookings/**").hasAnyRole("USER", "ADMIN")

                // admin only
                .requestMatchers("/api/v1/transactions/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/settlements/**").hasRole("ADMIN")

                .anyRequest().authenticated()
        );

        return http.build();
    }
}
