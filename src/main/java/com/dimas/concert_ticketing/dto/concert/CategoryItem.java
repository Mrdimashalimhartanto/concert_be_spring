package com.dimas.concert_ticketing.dto.concert;

import com.dimas.concert_ticketing.enums.TicketCategoryType;

import java.math.BigDecimal;

public record CategoryItem(
        Long id,
        TicketCategoryType type,
        BigDecimal price,
        Integer totalSeats,
        Integer availableSeats
) {}
