package com.dimas.concert_ticketing.dto.auth;

public record TokenResponse(
    String accessToken,
    String refreshToken,
    String tokenType,
    Long expiresInSeconds,
    String role
) {
    
}
