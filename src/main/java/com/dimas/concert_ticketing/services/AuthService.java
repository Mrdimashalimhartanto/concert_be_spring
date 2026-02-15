package com.dimas.concert_ticketing.services;

import com.dimas.concert_ticketing.dto.auth.*;
import com.dimas.concert_ticketing.entity.AppUser;
import com.dimas.concert_ticketing.entity.RefreshToken;
import com.dimas.concert_ticketing.enums.UserRole;
import com.dimas.concert_ticketing.repository.AppUserRepository;
import com.dimas.concert_ticketing.repository.RefreshTokenRepository;
import com.dimas.concert_ticketing.security.AppSecurityProperties;
import com.dimas.concert_ticketing.security.JwtService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final AppUserRepository userRepo;
    private final RefreshTokenRepository refreshRepo;
    private final JwtService jwtService;
    private final AppSecurityProperties props;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(AppUserRepository userRepo,
            RefreshTokenRepository refreshRepo,
            JwtService jwtService,
            AppSecurityProperties props) {
        this.userRepo = userRepo;
        this.refreshRepo = refreshRepo;
        this.jwtService = jwtService;
        this.props = props;
    }

    @Transactional
    public TokenResponse register(RegisterRequest req, UserRole role) {
        if (userRepo.existsByEmail(req.email())) {
            throw new IllegalArgumentException("Email already registered");
        }

        var user = new AppUser();
        user.setEmail(req.email().toLowerCase());
        user.setPasswordHash(encoder.encode(req.password()));
        user.setRole(role);
        user = userRepo.save(user);

        return issueTokens(user);
    }

    @Transactional
    public TokenResponse login(LoginRequest req) {
        AppUser user = userRepo.findByEmail(req.email().toLowerCase())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (!encoder.matches(req.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        return issueTokens(user);
    }

    @Transactional
    public TokenResponse refresh(RefreshRequest req) {
        var tokenStr = req.refreshToken();

        // validate JWT refresh
        if (!"refresh".equals(jwtService.getType(tokenStr))) {
            throw new IllegalArgumentException("Invalid refresh token type");
        }

        String email = jwtService.getSubject(tokenStr);

        // validate refresh token exists & not revoked & not expired in DB
        RefreshToken rt = refreshRepo.findByToken(tokenStr)
                .orElseThrow(() -> new IllegalArgumentException("Refresh token not found"));

        if (rt.getRevokedAt() != null)
            throw new IllegalArgumentException("Refresh token revoked");
        if (rt.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new IllegalArgumentException("Refresh token expired");

        AppUser user = userRepo.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        // rotate refresh token (best practice)
        rt.setRevokedAt(LocalDateTime.now());
        refreshRepo.save(rt);

        return issueTokens(user);
    }

    @Transactional
    public void logout(RefreshRequest req) {
        refreshRepo.findByToken(req.refreshToken()).ifPresent(rt -> {
            rt.setRevokedAt(LocalDateTime.now());
            refreshRepo.save(rt);
        });
    }

    private TokenResponse issueTokens(AppUser user) {
        long accessMin = props.getJwt().getAccessMinutes();
        long refreshDays = props.getJwt().getRefreshDays();

        String access = jwtService.generateAccessToken(user.getEmail(), user.getRole(), accessMin);
        String refresh = jwtService.generateRefreshToken(user.getEmail(), refreshDays);

        var rt = new RefreshToken();
        rt.setUser(user);
        rt.setToken(refresh);
        rt.setExpiresAt(LocalDateTime.now().plusDays(refreshDays));
        refreshRepo.save(rt);

        return new TokenResponse(
                access,
                refresh,
                "Bearer",
                accessMin * 60,
                user.getRole().name());
    }

}
