package com.bankingapp.dao.Transaction;

import com.bankingapp.model.Transaction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link TransactionDaoImpl}. No test cases yet.
 */
@DisplayName("TransactionDaoImpl")
class TransactionDaoImplTest {
    TransactionDao txDao = new TransactionDaoImpl();

    @Test
    void findById() {
        Transaction t = txDao.findById(1L);
        assertAll(
                () -> assertEquals("DEPOSIT", t.getTransactionType()),
                () -> assertEquals(0, new BigDecimal("500").compareTo(t.getAmount()))
        );
    }

    @Test
    void findByNullId() {
        assertThrows(NullPointerException.class, () -> txDao.findById(null));
    }




}