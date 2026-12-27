package com.example.bank.repository;
import java.util.*; import java.math.*;
import com.example.bank.domain.*;
import com.example.bank.exception.*;
import com.example.bank.repository.*;
import com.example.bank.service.*;
import com.example.bank.config.*;
import com.example.bank.ui.*;
import java.sql.*;
public class JdbcAccountRepository implements AccountRepository {
  public void save(Account... accounts) {
    try (Connection c = DatabaseConfig.getConnection()) {
      c.setAutoCommit(false);
      try {
        for (Account a : accounts) {
          Customer o = a.getOwner();
          run(c,"INSERT INTO customer(id,name,email) SELECT ?,?,? FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM customer WHERE id=?)", o.id(), o.name(), o.email(), o.id());
          run(c,"INSERT INTO account(account_number,customer_id,account_type,balance,overdraft_limit) VALUES (?,?,?,?,?) ON DUPLICATE KEY UPDATE balance=?",
            a.getNumber(), o.id(), a.getType().name(), a.getBalance(), a instanceof CurrentAccount x ? x.getOverdraft() : null, a.getBalance());
          for (Transaction t : a.getHistory()) if (!t.saved)
            run(c,"INSERT INTO transaction(account_number,tx_type,amount,balance_after) VALUES (?,?,?,?)", t.accountNumber, t.type.name(), t.amount, t.balanceAfter);
        }
        c.commit();
        for (Account a : accounts) a.getHistory().forEach(t -> t.saved = true);
      } catch (SQLException e) { c.rollback(); throw e; }
    } catch (SQLException e) { throw new RuntimeException("DB error: "+e.getMessage(), e); }
  }
  private void run(Connection c, String sql, Object... p) throws SQLException {
    try (PreparedStatement s = c.prepareStatement(sql)) { for (int i=0;i<p.length;i++) s.setObject(i+1,p[i]); s.executeUpdate(); } }
  public List<Account> findAll() {
    Map<String,Account> map = new LinkedHashMap<>();
    try (Connection c = DatabaseConfig.getConnection(); Statement s = c.createStatement()) {
      try (ResultSet r = s.executeQuery("SELECT a.*,c.name,c.email FROM account a JOIN customer c ON c.id=a.customer_id ORDER BY a.account_number")) {
        while (r.next()) {
          Customer o = new Customer(r.getString("customer_id"), r.getString("name"), r.getString("email"));
          String n = r.getString("account_number"); BigDecimal b = r.getBigDecimal("balance");
          map.put(n, r.getString("account_type").equals("SAVINGS") ? new SavingsAccount(n,o,b) : new CurrentAccount(n,o,b,r.getBigDecimal("overdraft_limit")));
        }
      }
      try (ResultSet r = s.executeQuery("SELECT * FROM transaction ORDER BY id")) {
        while (r.next()) map.get(r.getString("account_number")).getHistory().add(new Transaction(r.getString("account_number"),
          TransactionType.valueOf(r.getString("tx_type")), r.getBigDecimal("amount"), r.getBigDecimal("balance_after"), true));
      }
    } catch (SQLException e) { throw new RuntimeException("DB error: "+e.getMessage(), e); }
    return new ArrayList<>(map.values());
  }
}
