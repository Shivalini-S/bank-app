package com.example.bank.jpa.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@DiscriminatorValue("CURRENT")
public class CurrentAccountEntity extends AccountEntity {
    @Column(name = "overdraft_limit")
    private BigDecimal overdraftLimit;

    public BigDecimal getOverdraftLimit() { return overdraftLimit; }
    public void setOverdraftLimit(BigDecimal v) { this.overdraftLimit = v; }
}
