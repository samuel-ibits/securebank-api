package com.securebank.transaction.dto;

import com.securebank.transaction.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        String reference,
        UUID sourceAccountId,
        UUID destinationAccountId,
        TransactionType type,
        TransactionStatus status,
        BigDecimal amount,
        String currency,
        BigDecimal beforeBalance,
        BigDecimal afterBalance,
        String description,
        Instant createdAt
) {
    public static TransactionResponse from(BankingTransaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getReference(),
                transaction.getSourceAccount() == null ? null : transaction.getSourceAccount().getId(),
                transaction.getDestinationAccount() == null ? null : transaction.getDestinationAccount().getId(),
                transaction.getType(),
                transaction.getStatus(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getBeforeBalance(),
                transaction.getAfterBalance(),
                transaction.getDescription(),
                transaction.getCreatedAt()
        );
    }
}
