package com.example.bank.repository;
import java.util.*; import java.math.*;
import com.example.bank.domain.*;
import com.example.bank.exception.*;
import com.example.bank.repository.*;
import com.example.bank.service.*;
import com.example.bank.config.*;
import com.example.bank.ui.*;
public interface AccountRepository {
  void save(Account... accounts);
  List<Account> findAll();
  default Account findById(String n) {
    return findAll().stream().filter(a->a.getNumber().equalsIgnoreCase(n)).findFirst()
      .orElseThrow(()->new AccountNotFoundException("Account not found: "+n)); }
}
