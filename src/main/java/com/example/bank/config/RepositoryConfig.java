package com.example.bank.config;

import com.example.bank.jpa.adapter.JpaAccountRepositoryAdapter;
import com.example.bank.jpa.mapper.BankMapper;
import com.example.bank.jpa.repository.*;
import com.example.bank.repository.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.*;

@Configuration
public class RepositoryConfig {
    @Bean
    @ConditionalOnProperty(name = "bank.repository", havingValue = "memory")
    public AccountRepository memoryAccountRepository() {
        return new InMemoryAccountRepository();
    }

    @Bean
    @ConditionalOnProperty(name = "bank.repository", havingValue = "jdbc")
    public AccountRepository jdbcAccountRepository() {
        return new JdbcAccountRepository();
    }

    @Bean
    @ConditionalOnProperty(name = "bank.repository", havingValue = "jpa", matchIfMissing = true)
    public AccountRepository jpaAccountRepository(UserJpaRepository u, AccountJpaRepository a,
            TransactionJpaRepository t, BankMapper m) {
        return new JpaAccountRepositoryAdapter(u, a, t, m);
    }
}
