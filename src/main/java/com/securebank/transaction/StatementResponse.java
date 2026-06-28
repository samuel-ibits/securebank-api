package com.securebank.transaction;

import com.securebank.account.dto.AccountResponse;
import com.securebank.transaction.dto.TransactionResponse;

import java.time.LocalDate;
import java.util.List;

public record StatementResponse(AccountResponse account, LocalDate from, LocalDate to, List<TransactionResponse> transactions) {
}
