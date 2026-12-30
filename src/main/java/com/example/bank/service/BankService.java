package com.example.bank.service;
import java.util.*; import java.math.*;
import com.example.bank.domain.*;
import com.example.bank.repository.*;
import java.util.stream.*;
@org.springframework.stereotype.Service
public class BankService {
  private final AccountRepository repo;
  @org.springframework.beans.factory.annotation.Autowired(required=false)
  private JpaBankingService jpa;
  public BankService(AccountRepository r){ repo=r; }
  public Account open(AccountType type, Customer c, BigDecimal initial, BigDecimal overdraft) {
    if (type==AccountType.SAVINGS && initial.compareTo(SavingsAccount.MIN)<0) throw new IllegalArgumentException("Minimum deposit is 1000");
    String n = "ACC"+(1001+repo.findAll().size());
    Account a = type==AccountType.SAVINGS ? new SavingsAccount(n,c,BigDecimal.ZERO) : new CurrentAccount(n,c,BigDecimal.ZERO,overdraft);
    a.credit(initial, TransactionType.DEPOSIT); repo.save(a); return a; }
  public Account get(String n){ return repo.findById(n); }
  public List<Account> all(){ return repo.findAll(); }
  public void deposit(String n, BigDecimal x){ if (jpa!=null) { jpa.deposit(n,x); return; } Account a=get(n); a.credit(x,TransactionType.DEPOSIT); repo.save(a); }
  public void withdraw(String n, BigDecimal x){ if (jpa!=null) { jpa.withdraw(n,x); return; } Account a=get(n); a.debit(x,TransactionType.WITHDRAW); repo.save(a); }
  public void transfer(String f, String t, BigDecimal x){
    if (jpa!=null) { jpa.transfer(f,t,x); return; }
    if (f.equalsIgnoreCase(t)) throw new IllegalArgumentException("Same account");
    Account a=get(f), b=get(t); a.debit(x,TransactionType.TRANSFER_OUT); b.credit(x,TransactionType.TRANSFER_IN); repo.save(a,b); }
  public void applyInterest(){ for (Account a: all()) if (a instanceof SavingsAccount s) applyInterest(s.getNumber()); }
  public List<Account> highValue(BigDecimal min){ return all().stream().filter(a->a.getBalance().compareTo(min)>=0).toList(); }
  public Map<AccountType,BigDecimal> totals(){ return all().stream().collect(Collectors.groupingBy(Account::getType, Collectors.reducing(BigDecimal.ZERO, Account::getBalance, BigDecimal::add))); }
  public List<Transaction> topTransactions(int n){ if (jpa!=null) return jpa.getTopTransactions(n); return all().stream().flatMap(a->a.getHistory().stream()).sorted((a,b)->b.amount.compareTo(a.amount)).limit(n).toList(); }
  public Optional<Account> richest(){ return all().stream().max(Comparator.comparing(Account::getBalance)); }
  public Map<AccountType,List<Account>> grouped(){ return all().stream().collect(Collectors.groupingBy(Account::getType)); }
  public List<String> topCustomers(int n){
    return all().stream().collect(Collectors.groupingBy(a->a.getOwner().id()+" "+a.getOwner().name(), Collectors.reducing(BigDecimal.ZERO, Account::getBalance, BigDecimal::add)))
      .entrySet().stream().sorted((a,b)->b.getValue().compareTo(a.getValue())).limit(n).map(e->e.getKey()+" : "+e.getValue()).toList(); }
  public Account getAccount(String n){ return get(n); }
  public void applyInterest(String n){ if (jpa!=null) { jpa.applyInterest(n); return; } Account a=get(n);
    if (a instanceof SavingsAccount s) { s.applyInterest(); repo.save(s); }
    else throw new IllegalArgumentException("Interest applies only to savings accounts"); }
  public Map<AccountType,BigDecimal> depositsByType(){
    return all().stream().collect(Collectors.groupingBy(Account::getType, Collectors.flatMapping(
      a->a.getHistory().stream().filter(t->t.type==TransactionType.DEPOSIT).map(t->t.amount),
      Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)))); }
}
