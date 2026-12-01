package com.bankingapp.service;

import com.bankingapp.dao.Customer.CustomerDao;
import com.bankingapp.dao.Customer.CustomerDaoImpl;
import com.password4j.Hash;
import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.IOException;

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
    }

    @Test
    void updateProfile() {
    }
}