package com.bankingapp.dao.Customer;

import com.bankingapp.model.Account;
import com.bankingapp.model.Customer;
import com.bankingapp.service.HashStringHandler;
import com.bankingapp.util.Postgres.ConnectionUtil;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class CustomerDaoImplTest {
    private static final SecureRandom secureRand = new SecureRandom();
    CustomerDao customerDao = new CustomerDaoImpl();

    private static Customer getDefaultCustomer() {
        return new Customer(
                null,                           // customerId (set by the database)
                "Customer",                     // lastName
                "Test",                         // firstName
                LocalDate.of(1990, 1, 15),      // dateOfBirth
                "testcustomer" + UUID.randomUUID(), // username (must be unique)
                "hash_test",                    // passwordHash
                // ssn (must be unique); real SSNs never start with 9
                String.format("9%02d-%02d-%04d", secureRand.nextInt(100),
                        secureRand.nextInt(100), secureRand.nextInt(10000)),
                null                            // accountCreationDate (set by the database)
        );
    }

    // username is unique, so this holds at most one ID
    private Set<Long> idsFor(String username) {
        Customer found = customerDao.findByUsername(username);
        Set<Long> ids = new HashSet<>();
        if (found != null) {
            ids.add(found.getCustomerId());
        }
        return ids;
    }

    /// deletes only a customer that wasn't there before the test
    private void deleteFromCustomersSince(String username, Set<Long> before) throws SQLException {
        Set<Long> added = new HashSet<>(idsFor(username));
        added.removeAll(before);

        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM customers WHERE customer_id = ?")) {
            for (Long id : added) {
                ps.setLong(1, id);
                ps.executeUpdate();
            }
        }
    }
    @Test
    void passwordHashes() {
        /**
         * create a default user with a new custom password (passStr), (defaultUser)
         * create a hashStringHandler object (handler)
         * assertNotNull(handler
         *
         * get the hashedUserString as (hashedPass)
         */
        String passStr = "customPassword123";
        Customer defaultUser = getDefaultCustomer();
        defaultUser.setPasswordHash(new HashStringHandler().convertToArgon2(passStr));

        HashStringHandler handler = new HashStringHandler();
        String hashedPass = defaultUser.getPasswordHash();

        assertAll(
                () -> assertNotEquals(passStr, hashedPass),
                () -> assertTrue(hashedPass.startsWith("$argon2")),
                () -> assertTrue(handler.checkHash(passStr, hashedPass)),
                () -> assertFalse(handler.checkHash("wrongPassword", hashedPass))
        );
    }

    @Test
    @Order(1)
    void create() throws SQLException {
        /** sudo code
         * create default customer and extra customer 'c1'
         * c1 = dao.create(customer)
         *
         * assertNotNull(c1)
         *
         * tests
         * c1.customerID is not null
         * c1.password = customer.password
         * c1.ssn = customer.ssn
         *
         */
        Customer customer = getDefaultCustomer(), c1;
        Set<Long> before = idsFor(customer.getUsername());
        try {
            c1 = customerDao.create(customer);
            assertNotNull(c1);

            Set<Long> after = idsFor(customer.getUsername());
            after.removeAll(before);

            assertEquals(1, after.size());
            assertAll(
                    () -> assertNotNull(c1.getCustomerId()),
                    () -> assertEquals(c1.getCustomerId(), customer.getCustomerId()),
                    () -> assertEquals(c1.getSsn(), customer.getSsn())
            );
        } finally {
            //safely remove
            deleteFromCustomersSince(customer.getUsername(), before);
        }
    }

    @Test
    void findById() throws SQLException {
        Customer customer = getDefaultCustomer();
        Set<Long> before = idsFor(customer.getUsername());

        try {
            assertNotNull(customerDao.create(customer));

            Customer retrieved = customerDao.findById(customer.getCustomerId());
            assertNotNull(retrieved);


            assertSameCustomer(customer, retrieved);
        } finally {
            //safely remove even if assertion fails
            deleteFromCustomersSince(customer.getUsername(), before);
        }
    }

    @Test
    void findByUsername() throws SQLException {
        Customer customer = getDefaultCustomer();
        Set<Long> before = idsFor(customer.getUsername());

        try {
            assertNotNull(customerDao.create(customer));

            Customer retrieved = customerDao.findByUsername(customer.getUsername());
            assertNotNull(retrieved);

            assertSameCustomer(customer, retrieved);
        } finally {
            //safely remove even if assertion fails
            deleteFromCustomersSince(customer.getUsername(), before);
        }
    }

    @Test
    void update() throws SQLException {
        Customer customer = getDefaultCustomer();
        Set<Long> before = idsFor(customer.getUsername());

        try {
            assertNotNull(customerDao.create(customer));

            customer.setFirstName("Updated");
            customer.setLastName("Person");
            customer.setDateOfBirth(LocalDate.of(1985, 6, 30));
            customer.setPasswordHash("hash_updated");
            customer.setSsn(getDefaultCustomer().getSsn());

            assertTrue(customerDao.update(customer));

            Customer retrieved = customerDao.findById(customer.getCustomerId());
            assertNotNull(retrieved);

            assertSameCustomer(customer, retrieved);
        } finally {
            //safely remove even if assertion fails
            deleteFromCustomersSince(customer.getUsername(), before);
        }
    }

    private static void assertSameCustomer(Customer expected, Customer actual) {
        assertAll(
                () -> assertEquals(expected.getCustomerId(), actual.getCustomerId()),
                () -> assertEquals(expected.getFirstName(), actual.getFirstName()),
                () -> assertEquals(expected.getLastName(), actual.getLastName()),
                () -> assertEquals(expected.getDateOfBirth(), actual.getDateOfBirth()),
                () -> assertEquals(expected.getUsername(), actual.getUsername()),
                () -> assertEquals(expected.getPasswordHash(), actual.getPasswordHash()),
                () -> assertEquals(expected.getSsn(), actual.getSsn())
        );
    }
}
