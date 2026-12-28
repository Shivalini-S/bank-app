package com.example.bank.web.dto;

import com.example.bank.domain.Account;
import com.example.bank.domain.CurrentAccount;

public record AccountDto(
        String accountNumber,
        String customerId,
        String accountType,
        double balance,
        Double overdraftLimit,
        String customerName,
        String customerEmail
) {
    public static AccountDto from(Account a) {
        return new AccountDto(
                a.getNumber(),
                a.getOwner().id(),
                a.getType().name(),
                a.getBalance().doubleValue(),
                a instanceof CurrentAccount ca && ca.getOverdraft() != null
                        ? Double.valueOf(ca.getOverdraft().doubleValue()) : null,
                a.getOwner().name(),
                a.getOwner().email()
        );
    }
}
