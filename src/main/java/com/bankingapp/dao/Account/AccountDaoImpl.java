package com.bankingapp.dao.Account;

import com.bankingapp.model.Account;
import com.bankingapp.util.Postgres.ConnectionUtil;

import java.sql.Connection;
import java.util.List;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class AccountDaoImpl implements AccountDao{
    
    // US-05, US-06 — open checking / savings
    @Override
    public Account create(Account account) {
        String query = """
            INSERT INTO accounts
              (account_num, routing_num, customer_id, account_type, status, balance, closed_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setLong(1, account.getAccountNum());
            ps.setString(2, account.getRoutingNum());
            ps.setLong(3, account.getCustomerId());
            ps.setString(4, account.getAccountType());   // CHECKING or SAVINGS
            ps.setString(5, account.getStatus());        // usually ACTIVE
            ps.setBigDecimal(6, account.getBalance());   // usually 0.00
            ps.setObject(7, account.getClosedAt());      // usually null
            ps.executeUpdate();
            return account;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // US-08, US-10–15, US-20, US-22, US-24–26 — balance / txns / employee ops
    @Override
    public Account findByAccountNum(Long accountNum) {
        String query = "SELECT * FROM accounts WHERE account_num = ?";
    
        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement(query)) {
    
            ps.setLong(1, accountNum);
    
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Account(
                        rs.getLong("account_num"),
                        rs.getString("routing_num"),
                        rs.getLong("customer_id"),
                        rs.getString("account_type"),
                        rs.getString("status"),
                        rs.getBigDecimal("balance"),
                        rs.getObject("closed_at", LocalDateTime.class)
                    );
                }
            }
            return null;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // US-07, US-20 — view my / customer accounts
    @Override
    public List<Account> findByCustomerId(Long customerId) {
        String query = "SELECT * FROM accounts WHERE customer_id = ?";
        List<Account> accounts = new ArrayList<>();
    
        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement(query)) {
    
            ps.setLong(1, customerId);
    
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {  // while, not if — multiple rows
                    accounts.add(new Account(
                        rs.getLong("account_num"),
                        rs.getString("routing_num"),
                        rs.getLong("customer_id"),
                        rs.getString("account_type"),
                        rs.getString("status"),
                        rs.getBigDecimal("balance"),
                        rs.getObject("closed_at", LocalDateTime.class)
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return accounts;
    }

    // US-10–15, US-22 — deposit / withdraw / transfer / wire
    @Override
    public boolean updateBalance(Long accountNum, BigDecimal newBalance) throws NullPointerException {
        String query = "UPDATE accounts SET balance = ? WHERE account_num = ?";
    
        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement(query)) {
    
            ps.setBigDecimal(1, newBalance);
            ps.setLong(2, accountNum);
    
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // US-09, US-24, US-25 — close / freeze / unfreeze
    @Override
    public boolean updateStatus(Long accountNum, String status) throws NullPointerException {
        if (accountNum.equals(null) || status.equals(null)) {
            throw new NullPointerException("arguments must not be Null");
        }

        String query = "UPDATE accounts SET status = ? WHERE account_num = ?";
    
        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement(query)) {
    
            ps.setString(1, status);  // ACTIVE, FROZEN, or CLOSED
            ps.setLong(2, accountNum);
    
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

}
