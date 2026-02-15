package com.dimas.concert_ticketing.dto.concert;

import java.util.List;

public record AvailabilityResponse(
        Long concertId,
        List<CategoryItem> categories
) {}
