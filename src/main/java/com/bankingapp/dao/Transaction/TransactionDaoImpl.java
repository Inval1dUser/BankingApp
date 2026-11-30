package com.bankingapp.dao.Transaction;

import com.bankingapp.model.Transaction;
import com.bankingapp.util.Postgres.ConnectionUtil;
import org.bson.types.ObjectId;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TransactionDaoImpl implements TransactionDao {

    // US-10-15, US-18, US-22 - record deposit/withdraw/transfer/wire
    @Override
    public Transaction create(Transaction transaction) {
        String query = """
            INSERT INTO transactions (
                transaction_type, amount, resulting_balance,
                sender_account_num, sender_routing,
                receiver_routing, receiver_account_num,
                initiated_by_employee_id
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING transaction_id, transaction_date
            """;

        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, transaction.getTransactionType());
            ps.setBigDecimal(2, transaction.getAmount());
            ps.setBigDecimal(3, transaction.getResultingBalance());
            ps.setLong(4, transaction.getSenderAccountNum());
            ps.setString(5, transaction.getSenderRouting());
            ps.setString(6, transaction.getReceiverRouting());

            if (transaction.getReceiverAccountNum() != null) {
                ps.setLong(7, transaction.getReceiverAccountNum());
            } else {
                ps.setNull(7, Types.BIGINT);
            }

            if (transaction.getInitiatedByEmployeeId() != null) {
                ps.setLong(8, transaction.getInitiatedByEmployeeId());
            } else {
                ps.setNull(8, Types.BIGINT);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    transaction.setTransactionId(rs.getLong("transaction_id"));
                    transaction.setTransactionDate(rs.getObject("transaction_date", LocalDateTime.class));
                }
            }
        } catch (SQLException e) {
            return null;
        }
        return transaction;
    }

    // US-29 - link note to a transaction
    @Override
    public Transaction findById(Long transactionId) {
        String query = "SELECT * FROM transactions WHERE transaction_id = ?";

        try {
            Objects.requireNonNull(transactionId);
        } catch (NullPointerException e) {
            e.printStackTrace();
        }

        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setLong(1, transactionId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Transaction(
                        rs.getLong("transaction_id"),
                        rs.getObject("transaction_date", LocalDateTime.class),
                        rs.getString("transaction_type"),
                        rs.getBigDecimal("amount"),
                        rs.getBigDecimal("resulting_balance"),
                        rs.getLong("sender_account_num"),
                        rs.getString("sender_routing"),
                        rs.getString("receiver_routing"),
                        rs.getObject("receiver_account_num", Long.class),
                        rs.getObject("initiated_by_employee_id", Long.class)
                    );
                }
            }
            return null;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // US-16, US-18, US-20 - transaction history
    @Override
    public List<Transaction> findByAccountNum(Long accountNum) {
        String query = """
            SELECT * FROM transactions
             WHERE (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_OUT', 'WIRE') AND sender_account_num = ?)
                OR (transaction_type = 'TRANSFER_IN' AND receiver_account_num = ?)
             ORDER BY transaction_date DESC
            """;
        List<Transaction> list = new ArrayList<>();

        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setLong(1, accountNum);
            ps.setLong(2, accountNum);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(
                        rs.getLong("transaction_id"),
                        rs.getObject("transaction_date", LocalDateTime.class),
                        rs.getString("transaction_type"),
                        rs.getBigDecimal("amount"),
                        rs.getBigDecimal("resulting_balance"),
                        rs.getLong("sender_account_num"),
                        rs.getString("sender_routing"),
                        rs.getString("receiver_routing"),
                        rs.getObject("receiver_account_num", Long.class),
                        rs.getObject("initiated_by_employee_id", Long.class)
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // US-17 - filter history by type
    @Override
    public List<Transaction> findByAccountNumAndType(Long accountNum, String type) {
        String query = """
            SELECT * FROM transactions
             WHERE ((transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_OUT', 'WIRE') AND sender_account_num = ?)
                 OR (transaction_type = 'TRANSFER_IN' AND receiver_account_num = ?))
               AND transaction_type = ?
             ORDER BY transaction_date DESC
            """;
        List<Transaction> list = new ArrayList<>();

        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setLong(1, accountNum);
            ps.setLong(2, accountNum);
            ps.setString(3, type);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(
                        rs.getLong("transaction_id"),
                        rs.getObject("transaction_date", LocalDateTime.class),
                        rs.getString("transaction_type"),
                        rs.getBigDecimal("amount"),
                        rs.getBigDecimal("resulting_balance"),
                        rs.getLong("sender_account_num"),
                        rs.getString("sender_routing"),
                        rs.getString("receiver_routing"),
                        rs.getObject("receiver_account_num", Long.class),
                        rs.getObject("initiated_by_employee_id", Long.class)
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // US-17 - filter history by date
    @Override
    public List<Transaction> findByAccountNumAndDateRange(
            Long accountNum, LocalDateTime start, LocalDateTime end) {

        String query = """
            SELECT * FROM transactions
             WHERE ((transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_OUT', 'WIRE') AND sender_account_num = ?)
                 OR (transaction_type = 'TRANSFER_IN' AND receiver_account_num = ?))
               AND transaction_date >= ?
               AND transaction_date <= ?
             ORDER BY transaction_date DESC
            """;
        List<Transaction> list = new ArrayList<>();

        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setLong(1, accountNum);
            ps.setLong(2, accountNum);
            ps.setObject(3, start);
            ps.setObject(4, end);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(
                        rs.getLong("transaction_id"),
                        rs.getObject("transaction_date", LocalDateTime.class),
                        rs.getString("transaction_type"),
                        rs.getBigDecimal("amount"),
                        rs.getBigDecimal("resulting_balance"),
                        rs.getLong("sender_account_num"),
                        rs.getString("sender_routing"),
                        rs.getString("receiver_routing"),
                        rs.getObject("receiver_account_num", Long.class),
                        rs.getObject("initiated_by_employee_id", Long.class)
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
