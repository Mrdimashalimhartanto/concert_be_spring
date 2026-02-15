package com.dimas.concert_ticketing.controller;

import com.dimas.concert_ticketing.dto.auth.*;
import com.dimas.concert_ticketing.enums.UserRole;
import com.dimas.concert_ticketing.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth", description = "Authentication endpoints (register, login, refresh token, logout)")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @SecurityRequirements
    @Operation(
            summary = "Register user",
            description = "Mendaftarkan user baru (role default: USER). Mengembalikan accessToken & refreshToken."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Register success",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = TokenResponse.class),
                    examples = @ExampleObject(value = """
                    {
                      "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
                      "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
                      "tokenType": "Bearer",
                      "expiresInSeconds": 3600,
                      "role": "USER"
                    }
                    """)
            )
    )
    @ApiResponse(responseCode = "400", description = "Validation error", content = @Content)
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenResponse register(@Valid @RequestBody RegisterRequest req) {
        return authService.register(req, UserRole.USER);
    }

    @SecurityRequirements // PUBLIC
    @Operation(
            summary = "Login",
            description = "Login menggunakan email & password. Mengembalikan accessToken & refreshToken."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Login success",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = TokenResponse.class),
                    examples = @ExampleObject(value = """
                    {
                      "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
                      "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
                      "tokenType": "Bearer",
                      "expiresInSeconds": 3600,
                      "role": "ADMIN"
                    }
                    """)
            )
    )
    @ApiResponse(
            responseCode = "401",
            description = "Invalid credentials",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    examples = @ExampleObject(value = """
                    {
                      "status": 401,
                      "message": "Invalid credentials"
                    }
                    """)
            )
    )
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @SecurityRequirements // PUBLIC
    @Operation(
            summary = "Refresh token",
            description = "Generate accessToken baru menggunakan refreshToken yang valid."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Refresh success",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = TokenResponse.class),
                    examples = @ExampleObject(value = """
                    {
                      "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
                      "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
                      "tokenType": "Bearer",
                      "expiresInSeconds": 3600,
                      "role": "ADMIN"
                    }
                    """)
            )
    )
    @ApiResponse(responseCode = "401", description = "Invalid/expired refresh token", content = @Content)
    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest req) {
        return authService.refresh(req);
    }

    @SecurityRequirement(name = "bearerAuth") // PROTECTED
    @Operation(
            summary = "Logout",
            description = "Logout dengan revoke refreshToken. Endpoint ini butuh Authorization: Bearer <accessToken>."
    )
    @ApiResponse(responseCode = "204", description = "Logout success (No Content)")
    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshRequest req) {
        authService.logout(req);
    }
}
