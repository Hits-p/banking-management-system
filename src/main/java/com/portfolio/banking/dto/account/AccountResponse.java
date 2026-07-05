package com.portfolio.banking.dto.account;

import com.portfolio.banking.entity.enums.AccountStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(
        Long id,
        String accountNumber,
        String accountHolderName,
        BigDecimal balance,
        AccountStatus status,
        LocalDateTime createdAt
) {
}
