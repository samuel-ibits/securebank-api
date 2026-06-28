package com.securebank.common;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MoneyUtils {
    private MoneyUtils() {
    }

    public static BigDecimal normalize(BigDecimal amount) {
        if (amount == null) {
            throw new ApiException(org.springframework.http.HttpStatus.BAD_REQUEST, "INVALID_AMOUNT", "Amount is required");
        }
        if (amount.signum() <= 0) {
            throw new ApiException(org.springframework.http.HttpStatus.BAD_REQUEST, "INVALID_AMOUNT", "Amount must be greater than zero");
        }
        return amount.setScale(2, RoundingMode.HALF_EVEN);
    }
}
