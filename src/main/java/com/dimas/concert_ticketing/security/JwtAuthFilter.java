package com.dimas.concert_ticketing.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthFilter extends OncePerRequestFilter {

    private final AppSecurityProperties props;
    private final JwtService jwtService;

    public JwtAuthFilter(AppSecurityProperties props, JwtService jwtService) {
        this.props = props;
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        if (!props.isEnabled()) {
            chain.doFilter(request, response);
            return;
        }

        String auth = request.getHeader(HttpHeaders.AUTHORIZATION);

        // no token -> lanjut (endpoint public tetep jalan)
        if (auth == null || !auth.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        String token = auth.substring(7);

        try {
            jwtService.parse(token);

            String email = jwtService.getSubject(token);
            String role = jwtService.getRole(token); // ADMIN / USER

            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                String granted = (role != null && role.startsWith("ROLE_"))
                        ? role
                        : "ROLE_" + (role == null ? "USER" : role);

                var authorities = List.of(new SimpleGrantedAuthority(granted));

                var authentication = new UsernamePasswordAuthenticationToken(
                        email,
                        null,
                        authorities
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }

            chain.doFilter(request, response);

        } catch (Exception e) {
        response.setStatus(401);
        response.setContentType("application/json");
        response.getWriter().write(("""
            {"status":401,"error":"Unauthorized","type":"%s","message":"%s"}
        """).formatted(
            e.getClass().getSimpleName(),
            String.valueOf(e.getMessage()).replace("\"","'")
        ));
    }

    }
}
