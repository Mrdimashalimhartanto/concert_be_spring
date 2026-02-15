package com.dimas.concert_ticketing.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.ratelimit")
public class RateLimitProperties {
    private boolean enabled = true;
    private int limitPerMinute = 100;

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public int getLimitPerMinute() { return limitPerMinute; }
    public void setLimitPerMinute(int limitPerMinute) { this.limitPerMinute = limitPerMinute; }
}
