package com.example.bank.jpa.entity;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("SAVINGS")
public class SavingsAccountEntity extends AccountEntity {
}
