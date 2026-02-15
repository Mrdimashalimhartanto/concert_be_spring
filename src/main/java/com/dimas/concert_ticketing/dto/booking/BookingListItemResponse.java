package com.dimas.concert_ticketing.dto.booking;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.dimas.concert_ticketing.enums.BookingState;
import com.dimas.concert_ticketing.enums.PaymentMethod;

public record BookingListItemResponse(
    Long bookingId,
    Long concertId,
    Long ticketCategoryId,
    String buyerName,
        String buyerEmail,
        Integer qty,
        BigDecimal totalAmount,
        PaymentMethod paymentMethod,
        BookingState state,
        LocalDateTime createdAt,
        LocalDateTime expiresAt
) {
    
}
