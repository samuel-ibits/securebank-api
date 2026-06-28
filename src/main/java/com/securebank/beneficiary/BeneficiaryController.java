package com.securebank.beneficiary;

import com.securebank.beneficiary.dto.*;
import com.securebank.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/beneficiaries")
public class BeneficiaryController {
    private final BeneficiaryService beneficiaryService;

    public BeneficiaryController(BeneficiaryService beneficiaryService) {
        this.beneficiaryService = beneficiaryService;
    }

    @PostMapping
    ApiResponse<BeneficiaryResponse> add(@Valid @RequestBody CreateBeneficiaryRequest request) {
        return ApiResponse.ok("Beneficiary added successfully", beneficiaryService.add(request));
    }

    @GetMapping
    ApiResponse<List<BeneficiaryResponse>> list() {
        return ApiResponse.ok("Beneficiaries retrieved successfully", beneficiaryService.list());
    }

    @DeleteMapping("/{id}")
    ApiResponse<Void> delete(@PathVariable UUID id) {
        beneficiaryService.delete(id);
        return ApiResponse.ok("Beneficiary removed successfully", null);
    }
}
