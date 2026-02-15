package com.dimas.concert_ticketing.dto.transaction;

import com.dimas.concert_ticketing.enums.PaymentMethod;
import com.dimas.concert_ticketing.enums.TransactionStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(

        Long transactionId,
        String referenceNo,

        Long bookingId,

        // Concert Info
        Long concertId,
        String concertName,
        String concertArtist,

        // Buyer Info
        String buyerName,
        String buyerEmail,

        Integer quantity,
        BigDecimal totalAmount,

        PaymentMethod paymentMethod,
        TransactionStatus status,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime createdAt,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime paidAt,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime cancelledAt
) {}
