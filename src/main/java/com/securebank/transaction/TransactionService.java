package com.securebank.transaction;

import com.securebank.account.*;
import com.securebank.account.dto.AccountResponse;
import com.securebank.audit.AuditService;
import com.securebank.common.*;
import com.securebank.notification.NotificationService;
import com.securebank.security.CurrentUser;
import com.securebank.transaction.dto.*;
import com.securebank.user.AppUser;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.util.Comparator;
import java.util.UUID;

@Service
public class TransactionService {
    private final BankAccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final IdempotencyKeyRepository idempotencyKeyRepository;
    private final CurrentUser currentUser;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public TransactionService(BankAccountRepository accountRepository,
                              TransactionRepository transactionRepository,
                              IdempotencyKeyRepository idempotencyKeyRepository,
                              CurrentUser currentUser,
                              AuditService auditService,
                              NotificationService notificationService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.idempotencyKeyRepository = idempotencyKeyRepository;
        this.currentUser = currentUser;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    @Transactional
    public TransactionResponse deposit(DepositRequest request) {
        return idempotent("DEPOSIT", request.idempotencyKey(), () -> {
            BankAccount account = lockedOwnedAccount(request.accountId());
            BigDecimal amount = MoneyUtils.normalize(request.amount());
            BigDecimal before = account.credit(amount);
            BankingTransaction transaction = saveTransaction(null, account, TransactionType.DEPOSIT, amount, account.getCurrency(), before, account.getBalance(), request.description(), request.idempotencyKey());
            auditService.record(currentUser.id(), "DEPOSIT", null, "{\"transactionId\":\"" + transaction.getId() + "\"}");
            notificationService.notify(account.getUser(), "DEPOSIT", "Deposit successful", amount + " " + account.getCurrency() + " was deposited.");
            return transaction;
        });
    }

    @Transactional
    public TransactionResponse withdraw(WithdrawRequest request) {
        return idempotent("WITHDRAWAL", request.idempotencyKey(), () -> {
            BankAccount account = lockedOwnedAccount(request.accountId());
            BigDecimal amount = MoneyUtils.normalize(request.amount());
            BigDecimal before = account.debit(amount);
            BankingTransaction transaction = saveTransaction(account, null, TransactionType.WITHDRAWAL, amount, account.getCurrency(), before, account.getBalance(), request.description(), request.idempotencyKey());
            auditService.record(currentUser.id(), "WITHDRAWAL", null, "{\"transactionId\":\"" + transaction.getId() + "\"}");
            notificationService.notify(account.getUser(), "WITHDRAWAL", "Withdrawal successful", amount + " " + account.getCurrency() + " was withdrawn.");
            return transaction;
        });
    }

    @Transactional
    public TransactionResponse transfer(TransferRequest request) {
        return idempotent("TRANSFER", request.idempotencyKey(), () -> {
            BankAccount source = accountRepository.findById(request.sourceAccountId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND", "Source account not found"));
            BankAccount destination = accountRepository.findByAccountNumber(request.destinationAccountNumber())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "DESTINATION_ACCOUNT_NOT_FOUND", "Destination account not found"));
            if (!source.getUser().getId().equals(currentUser.id())) {
                throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_ACCESS_DENIED", "You cannot access this account");
            }
            if (source.getId().equals(destination.getId())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "SELF_TRANSFER_NOT_ALLOWED", "Cannot transfer to the same account");
            }
            var orderedIds = java.util.stream.Stream.of(source.getId(), destination.getId()).sorted(Comparator.naturalOrder()).toList();
            BankAccount first = accountRepository.findByIdForUpdate(orderedIds.get(0)).orElseThrow();
            BankAccount second = accountRepository.findByIdForUpdate(orderedIds.get(1)).orElseThrow();
            source = first.getId().equals(source.getId()) ? first : second;
            destination = first.getId().equals(destination.getId()) ? first : second;

            BigDecimal amount = MoneyUtils.normalize(request.amount());
            if (!source.getCurrency().equals(destination.getCurrency())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "CURRENCY_MISMATCH", "Transfers require matching currencies");
            }
            BigDecimal before = source.debit(amount);
            destination.credit(amount);
            BankingTransaction transaction = saveTransaction(source, destination, TransactionType.TRANSFER, amount, source.getCurrency(), before, source.getBalance(), request.description(), request.idempotencyKey());
            auditService.record(currentUser.id(), "TRANSFER", null, "{\"transactionId\":\"" + transaction.getId() + "\"}");
            notificationService.notify(source.getUser(), "TRANSFER_SENT", "Transfer sent", amount + " " + source.getCurrency() + " was sent.");
            notificationService.notify(destination.getUser(), "TRANSFER_RECEIVED", "Transfer received", amount + " " + destination.getCurrency() + " was received.");
            return transaction;
        });
    }

    public Page<TransactionResponse> history(Pageable pageable) {
        return transactionRepository.findVisibleToUser(currentUser.id(), pageable).map(TransactionResponse::from);
    }

    public TransactionResponse details(UUID id) {
        return transactionRepository.findVisibleById(id, currentUser.id())
                .map(TransactionResponse::from)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "TRANSACTION_NOT_FOUND", "Transaction not found"));
    }

    public StatementResponse statement(UUID accountId, LocalDate from, LocalDate to) {
        BankAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND", "Account not found"));
        if (!account.getUser().getId().equals(currentUser.id())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_ACCESS_DENIED", "You cannot access this account");
        }
        Instant start = from.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = to.plusDays(1).atStartOfDay(ZoneOffset.UTC).minusNanos(1).toInstant();
        return new StatementResponse(
                AccountResponse.from(account),
                from,
                to,
                transactionRepository.statement(accountId, start, end).stream().map(TransactionResponse::from).toList()
        );
    }

    private BankAccount lockedOwnedAccount(UUID accountId) {
        BankAccount account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND", "Account not found"));
        if (!account.getUser().getId().equals(currentUser.id())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_ACCESS_DENIED", "You cannot access this account");
        }
        return account;
    }

    private BankingTransaction saveTransaction(BankAccount source, BankAccount destination, TransactionType type, BigDecimal amount,
                                               String currency, BigDecimal before, BigDecimal after, String description, String idempotencyKey) {
        return transactionRepository.save(new BankingTransaction(
                "SBK-" + UUID.randomUUID().toString().replace("-", "").substring(0, 18).toUpperCase(),
                source,
                destination,
                type,
                TransactionStatus.SUCCESSFUL,
                amount,
                currency,
                before,
                after,
                description,
                idempotencyKey
        ));
    }

    private TransactionResponse idempotent(String operation, String key, java.util.function.Supplier<BankingTransaction> operationCall) {
        AppUser user = currentUser.entity();
        IdempotencyKey idem = idempotencyKeyRepository.findByUserIdAndKeyAndOperation(user.getId(), key, operation)
                .orElseGet(() -> {
                    try {
                        return idempotencyKeyRepository.saveAndFlush(new IdempotencyKey(user, key, operation));
                    } catch (DataIntegrityViolationException ex) {
                        return idempotencyKeyRepository.findByUserIdAndKeyAndOperation(user.getId(), key, operation)
                                .orElseThrow(() -> ex);
                    }
                });
        if (idem.getTransaction() != null) {
            return TransactionResponse.from(idem.getTransaction());
        }
        BankingTransaction transaction = operationCall.get();
        idem.complete(transaction);
        return TransactionResponse.from(transaction);
    }
}
