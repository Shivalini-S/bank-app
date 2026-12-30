package com.example.bank.jpa.adapter;

import com.example.bank.domain.*;
import com.example.bank.jpa.entity.*;
import com.example.bank.jpa.mapper.BankMapper;
import com.example.bank.jpa.repository.*;
import com.example.bank.repository.AccountRepository;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

public class JpaAccountRepositoryAdapter implements AccountRepository {
    private final UserJpaRepository userRepo;
    private final AccountJpaRepository accountRepo;
    private final TransactionJpaRepository txRepo;
    private final BankMapper mapper;

    public JpaAccountRepositoryAdapter(UserJpaRepository u, AccountJpaRepository a,
            TransactionJpaRepository t, BankMapper m) {
        userRepo = u;
        accountRepo = a;
        txRepo = t;
        mapper = m;
    }

    @Override
    @Transactional
    public void save(Account... accounts) {
        for (Account a : accounts) {
            UserEntity user = userRepo.findById(a.getOwner().id())
                    .orElseGet(() -> userRepo.save(mapper.toEntity(a.getOwner())));
            AccountEntity e = accountRepo.findById(a.getNumber()).orElse(null);
            if (e == null) e = mapper.toNewEntity(a, user);
            e.setBalance(a.getBalance());
            e = accountRepo.save(e);
            for (Transaction t : a.getHistory()) {
                if (t.saved) continue;
                txRepo.save(mapper.toNewTransactionEntity(t, e));
                t.saved = true;
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Account> findAll() {
        List<Account> result = new ArrayList<>();
        for (AccountEntity e : accountRepo.findAllWithDetails()) {
            Account a = mapper.toDomain(e);
            e.getTransactions().forEach(t -> a.getHistory().add(mapper.toDomain(t)));
            result.add(a);
        }
        result.sort(Comparator.comparing(Account::getNumber));
        return result;
    }
}
