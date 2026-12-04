package com.bankingapp.service;

import com.bankingapp.dao.Customer.CustomerDao;
import com.bankingapp.dao.Customer.CustomerDaoImpl;
import com.bankingapp.model.Customer;
import com.bankingapp.util.Postgres.ConnectionUtil;
import com.password4j.Hash;
import org.bson.codecs.jsr310.LocalDateCodec;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CustomerServiceTest {
    CustomerDao dao = new CustomerDaoImpl();
    CustomerService service = new CustomerService(dao);
    HashStringHandler handler = new HashStringHandler();
    private static final SecureRandom secureRand = new SecureRandom();

    /// a new, unsaved customer holding a plain-text password
    private static Customer getDefaultCustomer() {
        return new Customer(
                null,                               // customerId (set by the database)
                "Customer",                         // lastName
                "Test",                             // firstName
                LocalDate.of(1990, 1, 15),          // dateOfBirth
                "testcustomer" + UUID.randomUUID(), // username (must be unique)
                "testPassword123",                  // passwordHash (not hashed yet)
                // ssn (must be unique); real SSNs never start with 9
                String.format("9%02d-%02d-%04d", secureRand.nextInt(100),
                        secureRand.nextInt(100), secureRand.nextInt(10000)),
                null                                // accountCreationDate (set by the database)
        );
    }

    /// username of the first customer, or null if the table is empty
    private static String getFirstCustomerUsername() throws SQLException {
        String sql = "SELECT username FROM customers ORDER BY customer_id LIMIT 1";
        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString("username") : null;
        }
    }

    @Test
    @Order(1)
    void hashPassword() {
        /**
         * take a string password (initPass)
         * convert it to a hashed password with hashPassword (hashPass)
         *
         * assertNotEquals(initPass, hashPass)
         * assertTrue(checkHash())
         */

        String initPass = "himom";
        Hash hashPass = handler.hashString(initPass);

        assertNotNull(hashPass);
        assertNotEquals(initPass, hashPass);
        assertTrue(service.checkHash(initPass, hashPass.getResult())); //verify that initPass is hashed to the stored hashPass
    }

    @Test
    @Order(2)
    void register() throws SQLException {
        /**
         * make default Customer (customer)
         * make customer object with null username, password, firstname, lastname, ssn, and taken username
         * make one with valid text fields but too long ssn,
         * Customer tempObj;
         *
         * assertNotNull(customer)
         *
         * tmpObj = service.register(customer)
         * assertNotNull(tmpObj)
         * assertEquals(customer.getUsername(), tmpObj.getUsername())
         * assertThrows(IllegalArgumentException.class, register(customer1))
         * assertThrows(IllegalArgumentException.class, register(customer2))
         */

        Customer customer = getDefaultCustomer();
        assertNotNull(customer);
        String password = customer.getPasswordHash(); // still plain text here
        // kept so it can be deleted even if the bad-ssn registration wrongly succeeds
        String badSsnUsername = "testcustomer" + UUID.randomUUID();

        try {
            Customer tmpObj = service.register(customer.getUsername(), password,
                    customer.getFirstName(), customer.getLastName(),
                    customer.getDateOfBirth(), customer.getSsn());
            assertNotNull(tmpObj);

            assertAll(
                    () -> assertEquals(customer.getUsername(), tmpObj.getUsername()),
                    () -> assertNotNull(tmpObj.getCustomerId()),
                    // password is stored hashed and works for login
                    () -> assertNotEquals(password, tmpObj.getPasswordHash()),
                    () -> assertNotNull(service.login(customer.getUsername(), password)),
                    // every field null except the username, which is already taken by the first customer
                    () -> assertThrows(IllegalArgumentException.class, () -> service.register(
                            getFirstCustomerUsername(), null, null, null, null, null)),
                    // valid fields but too long ssn (10 digits)
                    () -> assertThrows(IllegalArgumentException.class, () -> service.register(
                            badSsnUsername, "testPassword123",
                            "Test", "Customer", LocalDate.of(1990, 1, 15),
                            String.format("9%02d-%02d-%05d", secureRand.nextInt(100),
                                    secureRand.nextInt(100), secureRand.nextInt(10000))))
            );
        } finally {
            deleteFromCustomersByUsername(customer.getUsername());
            deleteFromCustomersByUsername(badSsnUsername);
        }
    }

    /// deletes a test customer by username; refuses anything that isn't a test username
    private void deleteFromCustomersByUsername(String username) throws SQLException {
        if (username == null || !username.startsWith("testcustomer")) {
            throw new IllegalArgumentException("Refusing to delete non-test customer: " + username);
        }
        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM customers WHERE username = ?")) {
            ps.setString(1, username);
            ps.executeUpdate();
        }
    }

    @Test
    @Order(3)
    void login() {
        // sample customer from sample_data.sql
        String username = "alice";
        String password = "hash_alice";

        Customer customer = service.login(username, password);
        assertNotNull(customer);

        String storedHash = customer.getPasswordHash();

        assertAll(
                // customer details
                () -> assertNotNull(customer.getCustomerId()),
                () -> assertEquals(username, customer.getUsername()),
                () -> assertEquals("Alice", customer.getFirstName()),
                () -> assertEquals("Nguyen", customer.getLastName()),
                () -> assertEquals(LocalDate.of(1998, 2, 14), customer.getDateOfBirth()),
                () -> assertEquals("111-22-3333", customer.getSsn()),
                () -> assertNotNull(customer.getAccountCreationDate()),
                // password is stored hashed
                () -> assertNotEquals(password, storedHash),
                () -> assertTrue(handler.checkHash(password, storedHash)),
                // rejected logins
                () -> assertNull(service.login(username, "wrongPassword")),
                () -> assertNull(service.login(username, storedHash)),
                () -> assertNull(service.login(null, password)),
                () -> assertNull(service.login(username, null))
        );
    }
}