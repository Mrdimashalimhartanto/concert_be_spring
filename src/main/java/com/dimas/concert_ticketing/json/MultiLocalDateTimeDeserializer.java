package com.dimas.concert_ticketing.json;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MultiLocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME; // 2026-03-01T20:00:00
    private static final DateTimeFormatter SPACE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"); // 2026-03-01 20:00:00

    @Override
    public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String v = p.getValueAsString();
        if (v == null || v.isBlank()) return null;

        // normalize (trim + replace multiple spaces)
        v = v.trim().replaceAll("\\s+", " ");

        try {
            return LocalDateTime.parse(v, ISO);
        } catch (Exception ignored) {
            // fallback
        }
        return LocalDateTime.parse(v, SPACE);
    }
}
