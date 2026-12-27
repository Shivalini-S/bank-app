package com.example.bank.repository;
import java.util.*; import java.math.*;
import com.example.bank.domain.*;
import com.example.bank.exception.*;
import com.example.bank.repository.*;
import com.example.bank.service.*;
import com.example.bank.config.*;
import com.example.bank.ui.*;
public class InMemoryAccountRepository implements AccountRepository {
  private final Map<String,Account> map = new LinkedHashMap<>();
  public void save(Account... as){ for (Account a: as) map.put(a.getNumber(), a); }
  public List<Account> findAll(){ return new ArrayList<>(map.values()); }
}
