package com.dimas.concert_ticketing.dto.concert;

import java.math.BigDecimal;

public record SettlementResponse(
    Long concertId,
        Long totalBookings,
        Long totalTicketsSold,
        BigDecimal totalRevenue
) {

} 
