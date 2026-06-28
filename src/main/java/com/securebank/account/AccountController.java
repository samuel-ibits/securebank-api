package com.securebank.account;

import com.securebank.account.dto.*;
import com.securebank.common.ApiResponse;
import com.securebank.common.PageResponse;
import com.securebank.transaction.StatementResponse;
import com.securebank.transaction.TransactionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {
    private final AccountService accountService;
    private final TransactionService transactionService;

    public AccountController(AccountService accountService, TransactionService transactionService) {
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    @PostMapping
    ApiResponse<AccountResponse> create(@Valid @RequestBody CreateAccountRequest request) {
        return ApiResponse.ok("Account created successfully", accountService.create(request));
    }

    @GetMapping
    PageResponse<AccountResponse> own(Pageable pageable) {
        return PageResponse.from("Accounts retrieved successfully", accountService.own(pageable));
    }

    @GetMapping("/{accountId}")
    ApiResponse<AccountResponse> get(@PathVariable UUID accountId) {
        return ApiResponse.ok("Account retrieved successfully", accountService.ownDetails(accountId));
    }

    @GetMapping("/{accountId}/statement")
    ApiResponse<StatementResponse> statement(@PathVariable UUID accountId,
                                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ApiResponse.ok("Statement generated successfully", transactionService.statement(accountId, from, to));
    }
}
