package com.dimas.concert_ticketing.security;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.security")
public class AppSecurityProperties {

    private boolean enabled = true;

    @Valid
    private Jwt jwt = new Jwt();

    @Valid
    private BootstrapAdmin bootstrapAdmin = new BootstrapAdmin();

    // =======================
    // JWT CONFIG
    // =======================
    public static class Jwt {

        @NotBlank
        private String secret;

        @Min(1)
        private long accessMinutes = 60;

        @Min(1)
        private long refreshDays = 7;

        public String getSecret() { return secret; }
        public void setSecret(String secret) { this.secret = secret; }

        public long getAccessMinutes() { return accessMinutes; }
        public void setAccessMinutes(long accessMinutes) { this.accessMinutes = accessMinutes; }

        public long getRefreshDays() { return refreshDays; }
        public void setRefreshDays(long refreshDays) { this.refreshDays = refreshDays; }
    }

    // =======================
    // BOOTSTRAP ADMIN CONFIG
    // =======================
    public static class BootstrapAdmin {

        private boolean enabled = false;

        @NotBlank(message = "bootstrap-admin.email is required when enabled=true")
        private String email;

        @NotBlank(message = "bootstrap-admin.password is required when enabled=true")
        private String password;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    // =======================
    // ROOT GETTERS/SETTERS
    // =======================
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public Jwt getJwt() { return jwt; }
    public void setJwt(Jwt jwt) { this.jwt = jwt; }

    public BootstrapAdmin getBootstrapAdmin() { return bootstrapAdmin; }
    public void setBootstrapAdmin(BootstrapAdmin bootstrapAdmin) { this.bootstrapAdmin = bootstrapAdmin; }

    // =======================
    // CONVENIENCE METHODS
    // =======================
    public String getJwtSecret() { return jwt.getSecret(); }
    public long getAccessTokenMinutes() { return jwt.getAccessMinutes(); }
    public long getRefreshTokenDays() { return jwt.getRefreshDays(); }
}
