package com.dimas.concert_ticketing.dto.concert;

import com.dimas.concert_ticketing.enums.ConcertStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.List;

public record ConcertDetailResponse(
        Long id,
        String name,
        String artist,
        String venue,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
        LocalDateTime startTime,
        ConcertStatus status,
        List<CategoryItem> categories
) {}
