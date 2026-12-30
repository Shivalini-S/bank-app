package com.example.bank.jpa.mapper;

import com.example.bank.domain.*;
import com.example.bank.jpa.entity.*;
import org.springframework.stereotype.Component;

@Component
public class BankMapper {
    public UserEntity toEntity(Customer c) {
        UserEntity u = new UserEntity();
        u.setId(c.id());
        u.setName(c.name());
        u.setEmail(c.email());
        return u;
    }

    public Account toDomain(AccountEntity e) {
        UserEntity u = e.getCustomer();
        Customer o = new Customer(u.getId(), u.getName(), u.getEmail());
        if (e instanceof CurrentAccountEntity c)
            return new CurrentAccount(e.getAccountNumber(), o, e.getBalance(), c.getOverdraftLimit());
        return new SavingsAccount(e.getAccountNumber(), o, e.getBalance());
    }

    public AccountEntity toNewEntity(Account a, UserEntity owner) {
        AccountEntity e;
        if (a instanceof CurrentAccount c) {
            CurrentAccountEntity ce = new CurrentAccountEntity();
            ce.setOverdraftLimit(c.getOverdraft());
            e = ce;
        } else {
            e = new SavingsAccountEntity();
        }
        e.setAccountNumber(a.getNumber());
        e.setCustomer(owner);
        e.setBalance(a.getBalance());
        return e;
    }

    public Transaction toDomain(TransactionEntity t) {
        return new Transaction(t.getAccount().getAccountNumber(), t.getType(),
                t.getAmount(), t.getBalanceAfter(), true);
    }

    public TransactionEntity toNewTransactionEntity(Transaction t, AccountEntity owner) {
        TransactionEntity e = new TransactionEntity();
        e.setAccount(owner);
        e.setType(t.type);
        e.setAmount(t.amount);
        e.setBalanceAfter(t.balanceAfter);
        return e;
    }
}
