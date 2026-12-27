package com.example.bank.config;
import java.util.*; import java.math.*;
import com.example.bank.domain.*;
import com.example.bank.exception.*;
import com.example.bank.repository.*;
import com.example.bank.service.*;
import com.example.bank.config.*;
import com.example.bank.ui.*;
import java.sql.*;
public class DatabaseConfig {
  private static String env(String k, String d){ return System.getenv().getOrDefault(k,d); }
  public static Connection getConnection() throws SQLException {
    return DriverManager.getConnection(env("BANK_DB_URL","jdbc:mysql://localhost:3306/bank"), env("BANK_DB_USER","root"), env("BANK_DB_PASSWORD","root")); }
}
