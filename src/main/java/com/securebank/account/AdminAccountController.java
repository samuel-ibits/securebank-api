package com.securebank.account;

import com.securebank.account.dto.AccountResponse;
import com.securebank.common.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/accounts")
public class AdminAccountController {
    private final AccountService accountService;

    public AdminAccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    PageResponse<AccountResponse> all(Pageable pageable) {
        return PageResponse.from("Accounts retrieved successfully", accountService.all(pageable));
    }
}
