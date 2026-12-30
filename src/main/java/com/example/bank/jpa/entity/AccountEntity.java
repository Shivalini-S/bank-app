package com.example.bank.jpa.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "account")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "account_type")
public abstract class AccountEntity {
    @Id
    @Column(name = "account_number")
    private String accountNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id")
    private UserEntity customer;

    private BigDecimal balance;

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = java.time.LocalDateTime.now();
    }

    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime t) { this.createdAt = t; }

    @OneToMany(mappedBy = "account")
    @OrderBy("id ASC")
    private List<TransactionEntity> transactions = new ArrayList<>();

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String n) { this.accountNumber = n; }
    public UserEntity getCustomer() { return customer; }
    public void setCustomer(UserEntity c) { this.customer = c; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal b) { this.balance = b; }
    public List<TransactionEntity> getTransactions() { return transactions; }
}
