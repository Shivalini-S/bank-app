package com.example.bank;
import java.util.*; import java.math.*;
import com.example.bank.domain.*;
import com.example.bank.exception.*;
import com.example.bank.repository.*;
import com.example.bank.service.*;
import com.example.bank.config.*;
import com.example.bank.ui.*;
public class Main {
  public static void main(String[] args){ new BankUI(new BankService(new JdbcAccountRepository())).start(); }
}
