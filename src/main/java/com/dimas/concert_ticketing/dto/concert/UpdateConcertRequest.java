package com.dimas.concert_ticketing.dto.concert;

import com.dimas.concert_ticketing.enums.ConcertStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public record UpdateConcertRequest(
        @NotBlank String name,
        @NotBlank String artist,
        @NotBlank String venue,
        @NotNull @JsonFormat(pattern = "yyyy-MM-dd HH:mm") LocalDateTime startTime,
        @NotNull ConcertStatus status,
        List<UpdateCategoryRequest> categories // optional, boleh null
) {
    public record UpdateCategoryRequest(
            @NotNull String type,
            @NotNull String price,
            @NotNull Integer totalSeats
    ) {}
}
