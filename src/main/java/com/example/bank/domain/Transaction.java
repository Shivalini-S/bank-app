package com.example.bank.domain;
import java.util.*; import java.math.*;
import com.example.bank.domain.*;
import com.example.bank.exception.*;
import com.example.bank.repository.*;
import com.example.bank.service.*;
import com.example.bank.config.*;
import com.example.bank.ui.*;
public class Transaction {
  public final String accountNumber; public final TransactionType type; public final BigDecimal amount, balanceAfter; public boolean saved;
  public Transaction(String a, TransactionType t, BigDecimal amt, BigDecimal bal, boolean s) { accountNumber=a; type=t; amount=amt; balanceAfter=bal; saved=s; }
  public String toString() { return accountNumber+" | "+type+" | "+amount+" | balance "+balanceAfter; }
}
