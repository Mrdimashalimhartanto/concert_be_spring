package com.dimas.concert_ticketing.dto.concert;

import java.util.List;

public record PricingResponse(
        Long concertId,
        List<CategoryItem> categories
) {}
