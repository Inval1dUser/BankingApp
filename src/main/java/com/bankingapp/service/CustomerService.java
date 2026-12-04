package com.bankingapp.service;

import com.bankingapp.dao.Customer.CustomerDao;
import com.bankingapp.model.Customer;

import java.sql.SQLException;
import java.time.LocalDate;

public class CustomerService {
    final HashStringHandler handler = new HashStringHandler();
    private final CustomerDao customerDao;

    public CustomerService(CustomerDao customerDao){
        this.customerDao = customerDao;
    }

    protected boolean checkHash(String initStr, String hashPass) {
        return handler.checkHash(initStr, hashPass);
    }

    // US-01 - register a new customer
    public Customer register(String username, String password, 
                             String firstName, String lastName, 
                                    LocalDate dateOfBirth, String ssn) throws SQLException {
            if (username == null || username.trim().isEmpty()) {
                throw new IllegalArgumentException("Username is required.");
            }
            if (password == null || password.trim().isEmpty()) {
                throw new IllegalArgumentException("Password is required.");
            }
            if (firstName == null || firstName.trim().isEmpty() || lastName == null || lastName.trim().isEmpty()) {
                throw new IllegalArgumentException("First and last name are required.");
            }
            if (customerDao.findByUsername(username.trim()) != null) {
                throw new IllegalArgumentException("Username '" + username.trim() + "' is already taken.");
            }
            String digits;
            if (ssn == null) {
                digits = "";
            } else {
                digits = ssn.replace("-", "").trim();
            }
            if (!digits.matches("\\d{9}")) {
                throw new IllegalArgumentException("SSN must be 9 digits.");
            }
            ssn = digits.substring(0, 3) + "-" + digits.substring(3, 5) + "-" + digits.substring(5);

            Customer customer = new Customer(
                null,
                lastName.trim(),
                firstName.trim(),
                dateOfBirth,
                username.trim(),
                handler.convertToArgon2(password), //now stored in hashed form
                handler.hashSsn(ssn),
                LocalDate.now()
            );

            Customer saved = customerDao.create(customer);
            if (saved == null) {
                throw new IllegalArgumentException("That SSN is already registered.");
            }
            return saved;
        }

    // US-02 - login
    public Customer login(String username, String password){
       if(username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()){
            return null; 
        }
        Customer customer = customerDao.findByUsername(username.trim());
        if (customer == null){
            return null;
        }
        boolean isPasswordCorrect = handler.checkHash(password, customer.getPasswordHash());
        if (!Boolean.valueOf(isPasswordCorrect)) {
            return null;
        }

        return customer;
    }

    /*
     US-03: As a customer, I want to update my profile information so that my account details remain accurate.
     The first name, last name, username, password and date of birth can be changed.
    */

    public boolean changeFirstName(Long customerId, String newFirstName) {
        if (customerId == null) {
            return false;
        }
        if (newFirstName == null || newFirstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required.");
        }
        Customer stored = customerDao.findById(customerId);
        if (stored == null) {
            return false;
        }
        stored.setFirstName(newFirstName.trim());
        return customerDao.update(stored);
    }

    public boolean changeLastName(Long customerId, String newLastName) {
        if (customerId == null) {
            return false;
        }
        if (newLastName == null || newLastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name is required.");
        }
        Customer stored = customerDao.findById(customerId);
        if (stored == null) {
            return false;
        }
        stored.setLastName(newLastName.trim());
        return customerDao.update(stored);
    }

    public boolean changeUsername(Long customerId, String newUsername) {
        if (customerId == null) {
            return false;
        }
        if (newUsername == null || newUsername.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
        String username = newUsername.trim();

        Customer stored = customerDao.findById(customerId);
        if (stored == null) {
            return false;
        }
        Customer owner = customerDao.findByUsername(username);
        if (owner != null && !customerId.equals(owner.getCustomerId())) {
            throw new IllegalArgumentException("Username '" + username + "' is already taken.");
        }
        stored.setUsername(username);
        return customerDao.update(stored);
    }

    public boolean changePassword(Long customerId, String currentPassword, String newPassword) {
        if (customerId == null) {
            return false;
        }
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("New password is required.");
        }
        Customer stored = customerDao.findById(customerId);
        if (stored == null) {
            return false;
        }
        if (currentPassword == null || !handler.checkHash(currentPassword, stored.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        if (newPassword.equals(currentPassword)) {
            throw new IllegalArgumentException("New password must be different from the current one.");
        }
        stored.setPasswordHash(handler.convertToArgon2(newPassword));
        return customerDao.update(stored);
    }

    public boolean updateDateOfBirth(Long customerId, LocalDate dateOfBirth) {
        if (customerId == null) {
            return false;
        }
        if (dateOfBirth != null && dateOfBirth.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth cannot be in the future.");
        }
        Customer stored = customerDao.findById(customerId);
        if (stored == null) {
            return false;
        }
        stored.setDateOfBirth(dateOfBirth);
        return customerDao.update(stored);
    }
}
