package com.payments.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TransferResponse(
        UUID transactionId,
        Long fromAccountId,
        Long toAccountId,
        BigDecimal amount,
        String status,
        OffsetDateTime createdAt
) {
}