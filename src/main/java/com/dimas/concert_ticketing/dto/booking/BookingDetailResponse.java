package com.dimas.concert_ticketing.dto.booking;

import com.dimas.concert_ticketing.enums.BookingState;
import com.dimas.concert_ticketing.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BookingDetailResponse(

        Long bookingId,
        Long concertId,
        Long ticketCategoryId,

        String buyerName,
        String buyerEmail,

        Integer qty,

        BigDecimal pricePerTicket,
        BigDecimal totalAmount,

        PaymentMethod paymentMethod,
        BookingState state,

        LocalDateTime expiresAt,
        LocalDateTime createdAt

) {}
