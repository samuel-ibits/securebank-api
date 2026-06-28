package com.securebank.beneficiary.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateBeneficiaryRequest(
        @NotBlank String accountNumber,
        @NotBlank @Size(max = 100) String nickname
) {
}
