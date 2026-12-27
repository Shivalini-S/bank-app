package com.example.bank.domain;
import java.util.*; import java.math.*;
import com.example.bank.domain.*;
import com.example.bank.exception.*;
import com.example.bank.repository.*;
import com.example.bank.service.*;
import com.example.bank.config.*;
import com.example.bank.ui.*;
public abstract class Account {
  private final String number; private final Customer owner; protected BigDecimal balance;
  private final List<Transaction> history = new ArrayList<>();
  protected Account(String n, Customer o, BigDecimal b) { number=n; owner=o; balance=b; }
  public String getNumber(){return number;} public Customer getOwner(){return owner;}
  public BigDecimal getBalance(){return balance;} public List<Transaction> getHistory(){return history;}
  public abstract AccountType getType();
  protected abstract BigDecimal lowestAllowed();
  public void credit(BigDecimal amt, TransactionType t) { check(amt); balance=balance.add(amt); log(amt,t); }
  public void debit(BigDecimal amt, TransactionType t) {
    check(amt);
    if (balance.subtract(amt).compareTo(lowestAllowed())<0) throw new InsufficientFundsException("Insufficient funds in "+number);
    balance=balance.subtract(amt); log(amt,t); }
  private void check(BigDecimal a) { if (a.signum()<=0 || a.stripTrailingZeros().scale()>2) throw new IllegalArgumentException("Amount must be positive, max 2 decimals"); }
  private void log(BigDecimal a, TransactionType t) { history.add(new Transaction(number,t,a,balance,false)); }
  public String toString() { return number+" | "+getType()+" | Owner: "+owner.name()+" | Balance: "+balance; }
}
