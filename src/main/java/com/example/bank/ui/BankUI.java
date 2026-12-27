package com.example.bank.ui;
import java.util.*; import java.math.*;
import com.example.bank.domain.*;
import com.example.bank.exception.*;
import com.example.bank.repository.*;
import com.example.bank.service.*;
import com.example.bank.config.*;
import com.example.bank.ui.*;
public class BankUI {
  private final BankService s; private final Scanner in = new Scanner(System.in);
  public BankUI(BankService s){ this.s=s; }
  private String ask(String q){ System.out.print(q+": "); return in.nextLine().trim(); }
  private BigDecimal money(String q){ return new BigDecimal(ask(q)); }
  public void start(){
    while (true) {
      System.out.println("\n1) Open Savings 2) Open Current 3) Deposit 4) Withdraw 5) Transfer\n6) Balance 7) Statement 8) All Accounts 9) Apply Interest 10) High-Value\n11) Totals by Type 12) Top Transactions 13) Richest 14) Group by Type 15) Top Customers 0) Exit");
      try {
        switch (ask("Choose option")) {
          case "1" -> open(AccountType.SAVINGS);
          case "2" -> open(AccountType.CURRENT);
          case "3" -> s.deposit(ask("Account"), money("Amount"));
          case "4" -> s.withdraw(ask("Account"), money("Amount"));
          case "5" -> s.transfer(ask("From"), ask("To"), money("Amount"));
          case "6" -> System.out.println(s.get(ask("Account")).getBalance());
          case "7" -> s.get(ask("Account")).getHistory().forEach(System.out::println);
          case "8" -> s.all().forEach(System.out::println);
          case "9" -> s.applyInterest();
          case "10" -> s.highValue(money("Minimum balance")).forEach(System.out::println);
          case "11" -> System.out.println(s.totals());
          case "12" -> s.topTransactions(Integer.parseInt(ask("N"))).forEach(System.out::println);
          case "13" -> s.richest().ifPresent(System.out::println);
          case "14" -> s.grouped().forEach((k,v)->System.out.println(k+" -> "+v));
          case "15" -> s.topCustomers(Integer.parseInt(ask("N"))).forEach(System.out::println);
          case "0" -> { return; }
          default -> System.out.println("Invalid option");
        }
      } catch (NumberFormatException e) { System.out.println("Enter a valid number"); }
        catch (RuntimeException e) { System.out.println("Error: "+e.getMessage()); }
    }
  }
  private void open(AccountType t){
    Customer c = new Customer(ask("Customer ID"), ask("Name"), ask("Email"));
    BigDecimal first = money("Initial deposit");
    BigDecimal od = t==AccountType.CURRENT ? money("Overdraft limit") : BigDecimal.ZERO;
    System.out.println("Created: "+s.open(t,c,first,od)); }
}
