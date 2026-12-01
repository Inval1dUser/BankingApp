package com.bankingapp.service;

import com.bankingapp.dao.Customer.CustomerDao;
import com.bankingapp.dao.Customer.CustomerDaoImpl;
import com.bankingapp.model.Customer;
import com.password4j.Hash;
import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CustomerServiceTest {
    CustomerDao dao = new CustomerDaoImpl();
    CustomerService service = new CustomerService(dao);
    hashStringHandler handler = new hashStringHandler();

    @Test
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
    void register() {
    }

    @Test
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

    @Test
    void updateProfile() {
    }
}