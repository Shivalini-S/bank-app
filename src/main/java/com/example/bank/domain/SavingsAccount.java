package com.example.bank.domain;
import java.util.*; import java.math.*;
import com.example.bank.domain.*;
import com.example.bank.exception.*;
import com.example.bank.repository.*;
import com.example.bank.service.*;
import com.example.bank.config.*;
import com.example.bank.ui.*;
public class SavingsAccount extends Account {
  public static final BigDecimal MIN = new BigDecimal("1000"), RATE = new BigDecimal("0.04");
  public SavingsAccount(String n, Customer o, BigDecimal b) { super(n,o,b); }
  public AccountType getType(){ return AccountType.SAVINGS; }
  protected BigDecimal lowestAllowed(){ return MIN; }
  public void applyInterest(){ credit(balance.multiply(RATE).setScale(2, RoundingMode.HALF_UP), TransactionType.INTEREST); }
}
