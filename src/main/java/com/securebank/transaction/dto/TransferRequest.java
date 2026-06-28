package com.securebank.transaction.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferRequest(
        @NotNull UUID sourceAccountId,
        @NotBlank String destinationAccountNumber,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        String description,
        @NotBlank String idempotencyKey
) {
}
