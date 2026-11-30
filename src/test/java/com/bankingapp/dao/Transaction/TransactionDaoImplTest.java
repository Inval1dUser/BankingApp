package com.bankingapp.dao.Transaction;

import com.bankingapp.model.Transaction;
import com.bankingapp.util.Postgres.ConnectionUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link TransactionDaoImpl}. No test cases yet.
 */
@DisplayName("TransactionDaoImpl")
class TransactionDaoImplTest {
    TransactionDao txDao = new TransactionDaoImpl();
    static Transaction tr;

    private static Transaction getDefaultTransaction() {
        return new Transaction(
                null,
                null,
                "DEPOSIT",
                new BigDecimal("50.00"),
                new BigDecimal("1650.00"),
                1000000001L,
                "021000021",
                null,
                null,
                null
        );
    }

    @Test
    @DisplayName("existing id #1 is found")
    void findById() {
        Transaction t = txDao.findById(1L);
        assertNotNull(t);
        assertAll(
                () -> assertEquals(0, new BigDecimal("1500").compareTo(t.getResultingBalance())),
                () -> assertEquals("DEPOSIT", t.getTransactionType()),
                () -> assertEquals(0, new BigDecimal("500").compareTo(t.getAmount()))
        );
    }

    @Test
    @DisplayName("Invalid ID value throws NullPointerException")
    void findByNullId() {
        assertThrows(NullPointerException.class, () -> txDao.findById(null));
    }

    @Test
    @DisplayName("Creates a valid transaction object in postgres db")
    void transactionCreate() throws SQLException {
        tr = getDefaultTransaction();
        Set<Long> before = idsFor(tr.getSenderAccountNum());

        try {
            Transaction saved = txDao.create(tr);
            assertNotNull(saved);

            // create() doesn't return the new ID, so look for one that wasn't there before
            Set<Long> added = idsFor(tr.getSenderAccountNum());
            added.removeAll(before);
            assertEquals(1, added.size());
        } finally {
            // runs even if an assertion fails
            deleteTransactionsAddedSince(tr.getSenderAccountNum(), before);
        }
    }

    private Set<Long> idsFor(Long accountNum) {
        return txDao.findByAccountNum(accountNum).stream()
                .map(Transaction::getTransactionId)
                .collect(Collectors.toSet());
    }

    private void deleteTransactionsAddedSince(Long accountNum, Set<Long> before) throws SQLException {
        Set<Long> added = idsFor(accountNum);
        added.removeAll(before);

        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM transactions WHERE transaction_id = ?")) {
            for (Long id : added) {
                ps.setLong(1, id);
                ps.executeUpdate();
            }
        }
    }

    @Test
    @DisplayName("Date range search is inclusive and returns empty when nothing falls inside")
    void findByAccountNumAndDateRange() {
        // transaction 1 from sample_data.sql belongs to account 1000000001
        Long accountNum = 1000000001L;
        LocalDateTime date = txDao.findById(1L).getTransactionDate();

        // start and end are both the exact timestamp, so this checks the range is inclusive
        List<Transaction> exact = txDao.findByAccountNumAndDateRange(accountNum, date, date);
        List<Transaction> before = txDao.findByAccountNumAndDateRange(accountNum, date.minusYears(100), date.minusYears(99));
        List<Transaction> reversed = txDao.findByAccountNumAndDateRange(accountNum, date.plusDays(1), date.minusDays(1));

        assertAll(
                () -> assertTrue(exact.stream().anyMatch(t -> t.getTransactionId() == 1L)),
                () -> assertTrue(exact.stream().allMatch(t ->
                        date.equals(t.getTransactionDate())
                                && (accountNum.equals(t.getSenderAccountNum()) || accountNum.equals(t.getReceiverAccountNum())))),
                () -> assertTrue(before.isEmpty()),
                () -> assertTrue(reversed.isEmpty())
        );
    }

    @Test
    @DisplayName("Type search returns only that account's transactions of the given type")
    void findByAccountNumAndType() {
        Long accountNum = 1000000001L;
        List<Transaction> deposits = txDao.findByAccountNumAndType(accountNum, "DEPOSIT");

        assertAll(
                // transaction 1 from sample_data.sql is a deposit on this account
                () -> assertTrue(deposits.stream().anyMatch(t -> t.getTransactionId() == 1L)),
                () -> assertTrue(deposits.stream().allMatch(t ->
                        t.getTransactionType().equals("DEPOSIT")
                                && (accountNum.equals(t.getSenderAccountNum()) || accountNum.equals(t.getReceiverAccountNum()))))
        );
    }

    @Test
    void findByAccountNum() throws SQLException {
        tr = getDefaultTransaction();
        Long accountNum = tr.getSenderAccountNum();
        Set<Long> before = idsFor(accountNum);

        try {
            txDao.create(tr);
            List<Transaction> history = txDao.findByAccountNum(accountNum); // read after creating

            assertTrue(history.stream().anyMatch(t -> !before.contains(t.getTransactionId())));
        } finally {
            deleteTransactionsAddedSince(accountNum, before);
        }
    }
}
