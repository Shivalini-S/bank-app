package com.example.bank.domain;
import java.util.*; import java.math.*;
import com.example.bank.domain.*;
import com.example.bank.exception.*;
import com.example.bank.repository.*;
import com.example.bank.service.*;
import com.example.bank.config.*;
import com.example.bank.ui.*;
public class CurrentAccount extends Account {
  private final BigDecimal overdraft;
  public CurrentAccount(String n, Customer o, BigDecimal b, BigDecimal od) { super(n,o,b); overdraft=od; }
  public AccountType getType(){ return AccountType.CURRENT; }
  public BigDecimal getOverdraft(){ return overdraft; }
  protected BigDecimal lowestAllowed(){ return overdraft.negate(); }
}
