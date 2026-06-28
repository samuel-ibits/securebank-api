package com.securebank.transaction;

import com.securebank.account.BankAccountRepository;
import com.securebank.audit.AuditService;
import com.securebank.notification.NotificationService;
import com.securebank.security.CurrentUser;
import com.securebank.transaction.dto.DepositRequest;
import com.securebank.user.AppUser;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TransactionServiceTest {
    @Test
    void idempotencyReturnsExistingTransactionWithoutApplyingDepositAgain() {
        UUID userId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        AppUser user = mock(AppUser.class);
        when(user.getId()).thenReturn(userId);

        BankingTransaction existingTransaction = new BankingTransaction(
                "SBK-EXISTING",
                null,
                null,
                TransactionType.DEPOSIT,
                TransactionStatus.SUCCESSFUL,
                new BigDecimal("50.00"),
                "USD",
                BigDecimal.ZERO,
                new BigDecimal("50.00"),
                "first deposit",
                "idem-1"
        );
        IdempotencyKey existingKey = new IdempotencyKey(user, "idem-1", "DEPOSIT");
        existingKey.complete(existingTransaction);

        BankAccountRepository accountRepository = mock(BankAccountRepository.class);
        TransactionRepository transactionRepository = mock(TransactionRepository.class);
        IdempotencyKeyRepository idempotencyKeyRepository = mock(IdempotencyKeyRepository.class);
        CurrentUser currentUser = mock(CurrentUser.class);
        AuditService auditService = mock(AuditService.class);
        NotificationService notificationService = mock(NotificationService.class);

        when(currentUser.entity()).thenReturn(user);
        when(idempotencyKeyRepository.findByUserIdAndKeyAndOperation(userId, "idem-1", "DEPOSIT"))
                .thenReturn(Optional.of(existingKey));

        TransactionService service = new TransactionService(
                accountRepository,
                transactionRepository,
                idempotencyKeyRepository,
                currentUser,
                auditService,
                notificationService
        );

        var response = service.deposit(new DepositRequest(accountId, new BigDecimal("50.00"), "duplicate", "idem-1"));

        assertThat(response.reference()).isEqualTo("SBK-EXISTING");
        verify(accountRepository, never()).findByIdForUpdate(accountId);
        verify(transactionRepository, never()).save(any());
    }
}
