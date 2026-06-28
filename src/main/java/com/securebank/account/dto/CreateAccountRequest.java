package com.securebank.account.dto;

import com.securebank.account.AccountType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CreateAccountRequest(
        @NotNull AccountType accountType,
        @Pattern(regexp = "^[A-Z]{3}$") String currency
) {
}
