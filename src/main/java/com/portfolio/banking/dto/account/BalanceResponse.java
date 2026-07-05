package com.portfolio.banking.dto.account;

import java.math.BigDecimal;

public record BalanceResponse(
        String accountNumber,
        BigDecimal balance
) {
}
