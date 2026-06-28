package com.securebank.transaction;

import com.securebank.common.ApiException;
import com.securebank.common.MoneyUtils;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyUtilsTest {
    @Test
    void normalizesMoneyToTwoDecimals() {
        assertThat(MoneyUtils.normalize(new BigDecimal("12.345")))
                .isEqualByComparingTo("12.34");
    }

    @Test
    void rejectsZeroAndNegativeAmounts() {
        assertThatThrownBy(() -> MoneyUtils.normalize(BigDecimal.ZERO))
                .isInstanceOf(ApiException.class)
                .hasMessage("Amount must be greater than zero");
    }
}
