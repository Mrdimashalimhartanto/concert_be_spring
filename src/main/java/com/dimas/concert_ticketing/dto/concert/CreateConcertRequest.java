package com.dimas.concert_ticketing.dto.concert;

import com.dimas.concert_ticketing.enums.ConcertStatus;
import com.dimas.concert_ticketing.enums.TicketCategoryType;
import com.dimas.concert_ticketing.json.MultiLocalDateTimeDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CreateConcertRequest(
        @NotBlank String name,
        @NotBlank String artist,
        @NotBlank String venue,

        @NotNull
        @JsonDeserialize(using = MultiLocalDateTimeDeserializer.class)
        LocalDateTime startTime,

        @NotNull ConcertStatus status,

        @NotEmpty
        List<@Valid CreateCategoryRequest> categories
) {

    public record CreateCategoryRequest(
            @NotNull TicketCategoryType type,

            @NotNull
            @DecimalMin(value = "0.0", inclusive = false, message = "price must be > 0")
            BigDecimal price,

            @NotNull
            @Min(value = 1, message = "totalSeats must be >= 1")
            Integer totalSeats
    ) {}
}
