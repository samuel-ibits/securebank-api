package com.securebank.beneficiary;

import com.securebank.account.BankAccount;
import com.securebank.account.BankAccountRepository;
import com.securebank.beneficiary.dto.*;
import com.securebank.common.ApiException;
import com.securebank.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class BeneficiaryService {
    private final BeneficiaryRepository beneficiaryRepository;
    private final BankAccountRepository accountRepository;
    private final CurrentUser currentUser;

    public BeneficiaryService(BeneficiaryRepository beneficiaryRepository, BankAccountRepository accountRepository, CurrentUser currentUser) {
        this.beneficiaryRepository = beneficiaryRepository;
        this.accountRepository = accountRepository;
        this.currentUser = currentUser;
    }

    @Transactional
    public BeneficiaryResponse add(CreateBeneficiaryRequest request) {
        BankAccount account = accountRepository.findByAccountNumber(request.accountNumber())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "BENEFICIARY_ACCOUNT_NOT_FOUND", "Beneficiary account not found"));
        UUID userId = currentUser.id();
        if (account.getUser().getId().equals(userId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "SELF_BENEFICIARY_NOT_ALLOWED", "Cannot add your own account as beneficiary");
        }
        if (beneficiaryRepository.existsByUserIdAndAccountId(userId, account.getId())) {
            throw new ApiException(HttpStatus.CONFLICT, "BENEFICIARY_ALREADY_EXISTS", "Beneficiary already exists");
        }
        return BeneficiaryResponse.from(beneficiaryRepository.save(new Beneficiary(currentUser.entity(), account, request.nickname())));
    }

    public List<BeneficiaryResponse> list() {
        return beneficiaryRepository.findByUserId(currentUser.id()).stream().map(BeneficiaryResponse::from).toList();
    }

    @Transactional
    public void delete(UUID id) {
        Beneficiary beneficiary = beneficiaryRepository.findByIdAndUserId(id, currentUser.id())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "BENEFICIARY_NOT_FOUND", "Beneficiary not found"));
        beneficiaryRepository.delete(beneficiary);
    }
}
