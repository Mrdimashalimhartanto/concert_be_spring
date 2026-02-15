package com.dimas.concert_ticketing.dto.transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.dimas.concert_ticketing.enums.TransactionStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

public record TransactionListItemResponse(
        Long transactionId,
        String referenceNo,
        Long bookingId,
        String buyerEmail,
        String concertName,
        TransactionStatus status,
        BigDecimal amount,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime createdAt
) {}
