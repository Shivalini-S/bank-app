package com.example.bank.service;

import com.example.bank.domain.*;
import com.example.bank.exception.*;
import com.example.bank.jpa.entity.*;
import com.example.bank.jpa.mapper.BankMapper;
import com.example.bank.jpa.repository.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
@ConditionalOnProperty(name = "bank.repository", havingValue = "jpa", matchIfMissing = true)
public class JpaBankingService {
    private final AccountJpaRepository accounts;
    private final TransactionJpaRepository transactions;
    private final BankMapper mapper;

    public JpaBankingService(AccountJpaRepository a, TransactionJpaRepository t, BankMapper m) {
        accounts = a;
        transactions = t;
        mapper = m;
    }

    public void deposit(String n, BigDecimal x) {
        AccountEntity e = lock(n);
        Account a = mapper.toDomain(e);
        a.credit(x, TransactionType.DEPOSIT);
        persist(a, e, null);
    }

    public void withdraw(String n, BigDecimal x) {
        AccountEntity e = lock(n);
        Account a = mapper.toDomain(e);
        a.debit(x, TransactionType.WITHDRAW);
        persist(a, e, null);
    }

    public void transfer(String f, String t, BigDecimal x) {
        if (f.equalsIgnoreCase(t)) throw new IllegalArgumentException("Same account");
        boolean fromFirst = f.compareToIgnoreCase(t) < 0;
        AccountEntity first = lock(fromFirst ? f : t);
        AccountEntity second = lock(fromFirst ? t : f);
        AccountEntity from = fromFirst ? first : second;
        AccountEntity to = fromFirst ? second : first;
        Account a = mapper.toDomain(from);
        Account b = mapper.toDomain(to);
        a.debit(x, TransactionType.TRANSFER_OUT);
        b.credit(x, TransactionType.TRANSFER_IN);
        persist(a, from, "Transfer to " + b.getNumber());
        persist(b, to, "Transfer from " + a.getNumber());
    }

    public void applyInterest(String n) {
        AccountEntity e = lock(n);
        Account a = mapper.toDomain(e);
        if (!(a instanceof SavingsAccount s))
            throw new IllegalArgumentException("Interest applies only to savings accounts");
        s.applyInterest();
        persist(a, e, null);
    }

    @Transactional(readOnly = true)
    public List<Transaction> getTopTransactions(int n) {
        return transactions.findTopByAmountDesc(PageRequest.of(0, Math.max(1, n)))
                .stream().map(mapper::toDomain).toList();
    }

    private AccountEntity lock(String n) {
        return accounts.findWithLockByAccountNumber(n)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + n));
    }

    private void persist(Account a, AccountEntity e, String description) {
        e.setBalance(a.getBalance());
        for (Transaction t : a.getHistory()) {
            TransactionEntity te = mapper.toNewTransactionEntity(t, e);
            te.setDescription(description);
            transactions.save(te);
        }
    }
}
