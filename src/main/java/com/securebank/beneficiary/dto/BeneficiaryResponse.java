package com.securebank.beneficiary.dto;

import com.securebank.beneficiary.Beneficiary;

import java.time.Instant;
import java.util.UUID;

public record BeneficiaryResponse(UUID id, UUID accountId, String accountNumber, String accountName, String nickname, Instant createdAt) {
    public static BeneficiaryResponse from(Beneficiary beneficiary) {
        return new BeneficiaryResponse(
                beneficiary.getId(),
                beneficiary.getAccount().getId(),
                beneficiary.getAccount().getAccountNumber(),
                beneficiary.getAccount().getAccountName(),
                beneficiary.getNickname(),
                beneficiary.getCreatedAt()
        );
    }
}
