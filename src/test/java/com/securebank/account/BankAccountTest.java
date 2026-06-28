package com.securebank.account;

import com.securebank.common.ApiException;
import com.securebank.user.AppUser;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class BankAccountTest {
    @Test
    void debitPreventsNegativeBalance() {
        BankAccount account = new BankAccount(mock(AppUser.class), "2200000001", "Test User", AccountType.SAVINGS, "USD");

        assertThatThrownBy(() -> account.debit(new BigDecimal("10.00")))
                .isInstanceOf(ApiException.class)
                .hasMessage("Insufficient balance");

        assertThat(account.getBalance()).isEqualByComparingTo("0.00");
    }

    @Test
    void creditAndDebitUseBigDecimalBalance() {
        BankAccount account = new BankAccount(mock(AppUser.class), "2200000002", "Test User", AccountType.CURRENT, "USD");

        account.credit(new BigDecimal("100.25"));
        account.debit(new BigDecimal("40.10"));

        assertThat(account.getBalance()).isEqualByComparingTo("60.15");
    }
}
