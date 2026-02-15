package com.dimas.concert_ticketing.dto.booking;

import com.dimas.concert_ticketing.enums.BookingState;

public record CancelBookingResponse(
        Long bookingId,
        BookingState state,
        String message
) {}
