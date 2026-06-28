package com.securebank.audit;

import com.securebank.common.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/audit-logs")
public class AuditController {
    private final AuditLogRepository repository;

    public AuditController(AuditLogRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    PageResponse<AuditLog> list(Pageable pageable) {
        return PageResponse.from("Audit logs retrieved successfully", repository.findAll(pageable));
    }
}
