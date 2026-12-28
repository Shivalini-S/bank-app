package com.example.bank.web.dto;

import com.example.bank.domain.Transaction;

public record TransactionDto(
        long id,
        String accountNumber,
        String type,
        double amount,
        double balanceAfter,
        String description,
        String createdAt
) {
    /** id is synthetic for Phase 8 (list index). Real IDs arrive with JPA in Phase 9. */
    public static TransactionDto from(Transaction t, long id) {
        return new TransactionDto(
                id,
                t.accountNumber,
                t.type.name(),
                t.amount.doubleValue(),
                t.balanceAfter.doubleValue(),
                t.type.name().replace('_', ' '),
                null
        );
    }
}
