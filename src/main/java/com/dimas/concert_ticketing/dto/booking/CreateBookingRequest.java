package com.dimas.concert_ticketing.dto.booking;

import com.dimas.concert_ticketing.enums.PaymentMethod;
import jakarta.validation.constraints.*;

public record CreateBookingRequest(
        @NotNull Long concertId,
        @NotNull Long ticketCategoryId,
        @NotBlank String buyerName,
        @Email @NotBlank String buyerEmail,
        @Min(1) @Max(10) Integer qty,
        @NotNull PaymentMethod paymentMethod
) {}
