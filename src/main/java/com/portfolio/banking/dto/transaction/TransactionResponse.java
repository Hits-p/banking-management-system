package com.portfolio.banking.dto.transaction;

import com.portfolio.banking.entity.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        String transactionReference,
        TransactionType type,
        BigDecimal amount,
        BigDecimal balanceAfter,
        String accountNumber,
        String relatedAccountNumber,
        String description,
        LocalDateTime createdAt
) {
}
