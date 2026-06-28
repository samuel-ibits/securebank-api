package com.securebank.transaction;

import com.securebank.common.ApiResponse;
import com.securebank.common.PageResponse;
import com.securebank.transaction.dto.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/deposit")
    ApiResponse<TransactionResponse> deposit(@Valid @RequestBody DepositRequest request) {
        return ApiResponse.ok("Deposit completed successfully", transactionService.deposit(request));
    }

    @PostMapping("/withdraw")
    ApiResponse<TransactionResponse> withdraw(@Valid @RequestBody WithdrawRequest request) {
        return ApiResponse.ok("Withdrawal completed successfully", transactionService.withdraw(request));
    }

    @PostMapping("/transfer")
    ApiResponse<TransactionResponse> transfer(@Valid @RequestBody TransferRequest request) {
        return ApiResponse.ok("Transfer completed successfully", transactionService.transfer(request));
    }

    @GetMapping
    PageResponse<TransactionResponse> history(Pageable pageable) {
        return PageResponse.from("Transactions retrieved successfully", transactionService.history(pageable));
    }

    @GetMapping("/{transactionId}")
    ApiResponse<TransactionResponse> details(@PathVariable UUID transactionId) {
        return ApiResponse.ok("Transaction retrieved successfully", transactionService.details(transactionId));
    }
}
