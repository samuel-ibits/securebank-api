package com.securebank.transaction;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<BankingTransaction, UUID> {
    @Query("""
            select t from BankingTransaction t
            left join t.sourceAccount source
            left join t.destinationAccount destination
            where source.user.id = :userId or destination.user.id = :userId
            """)
    Page<BankingTransaction> findVisibleToUser(UUID userId, Pageable pageable);

    @Query("""
            select t from BankingTransaction t
            left join t.sourceAccount source
            left join t.destinationAccount destination
            where t.id = :id and (source.user.id = :userId or destination.user.id = :userId)
            """)
    Optional<BankingTransaction> findVisibleById(UUID id, UUID userId);

    @Query("""
            select t from BankingTransaction t
            where (t.sourceAccount.id = :accountId or t.destinationAccount.id = :accountId)
            and t.createdAt between :from and :to
            order by t.createdAt asc
            """)
    java.util.List<BankingTransaction> statement(UUID accountId, Instant from, Instant to);
}
