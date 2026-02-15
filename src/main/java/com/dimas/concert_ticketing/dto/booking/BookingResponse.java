package com.dimas.concert_ticketing.dto.booking;

import com.dimas.concert_ticketing.enums.BookingState;
import com.dimas.concert_ticketing.enums.PaymentMethod;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record BookingResponse(
        Long bookingId,
        BookingState state,
        PaymentMethod paymentMethod,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm") LocalDateTime expiresAt
) {}
