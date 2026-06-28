package com.securebank.account;

import com.securebank.audit.AuditService;
import com.securebank.common.ApiException;
import com.securebank.account.dto.*;
import com.securebank.notification.NotificationService;
import com.securebank.security.CurrentUser;
import com.securebank.user.AppUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.UUID;

@Service
public class AccountService {
    private final BankAccountRepository accountRepository;
    private final CurrentUser currentUser;
    private final AuditService auditService;
    private final NotificationService notificationService;
    private final SecureRandom random = new SecureRandom();

    public AccountService(BankAccountRepository accountRepository,
                          CurrentUser currentUser,
                          AuditService auditService,
                          NotificationService notificationService) {
        this.accountRepository = accountRepository;
        this.currentUser = currentUser;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    @Transactional
    public AccountResponse create(CreateAccountRequest request) {
        AppUser user = currentUser.entity();
        String fullName = user.getFirstName() + " " + user.getLastName();
        BankAccount account = accountRepository.save(new BankAccount(
                user,
                generateAccountNumber(),
                fullName,
                request.accountType(),
                request.currency() == null ? "USD" : request.currency()
        ));
        auditService.record(user.getId(), "ACCOUNT_CREATED", null, "{\"accountId\":\"" + account.getId() + "\"}");
        notificationService.notify(user, "ACCOUNT_CREATED", "Account created", "Your account " + account.getAccountNumber() + " is ready.");
        return AccountResponse.from(account);
    }

    public Page<AccountResponse> own(Pageable pageable) {
        return accountRepository.findByUserId(currentUser.id(), pageable).map(AccountResponse::from);
    }

    public AccountResponse ownDetails(UUID accountId) {
        return AccountResponse.from(requireOwnAccount(accountId));
    }

    public Page<AccountResponse> all(Pageable pageable) {
        return accountRepository.findAll(pageable).map(AccountResponse::from);
    }

    public BankAccount requireOwnAccount(UUID accountId) {
        BankAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND", "Account not found"));
        if (!account.getUser().getId().equals(currentUser.id())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_ACCESS_DENIED", "You cannot access this account");
        }
        return account;
    }

    private String generateAccountNumber() {
        for (int i = 0; i < 10; i++) {
            String candidate = "22" + (10000000 + random.nextInt(90000000));
            if (!accountRepository.existsByAccountNumber(candidate)) {
                return candidate;
            }
        }
        throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "ACCOUNT_NUMBER_GENERATION_FAILED", "Could not generate account number");
    }
}
