package com.securebank.transaction;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;
import java.util.UUID;

public interface IdempotencyKeyRepository extends JpaRepository<IdempotencyKey, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<IdempotencyKey> findByUserIdAndKeyAndOperation(UUID userId, String key, String operation);
}
