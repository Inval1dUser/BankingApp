package com.bankingapp.service;

import com.bankingapp.dao.Customer.CustomerDao;
import com.bankingapp.model.Customer;

import java.sql.SQLException;
import java.time.LocalDate;

public class CustomerService {
    final hashStringHandler handler = new hashStringHandler();
    private final CustomerDao customerDao;

    public CustomerService(CustomerDao customerDao){
        this.customerDao = customerDao;
    }

    protected boolean checkHash(String initStr, String hashPass) {
        return handler.checkHash(initStr, hashPass);
    }

    /*
    convert password to hash
      - hashPassword(String password)
    convert Hash object to string
       - getHashasString(Hash hash)
    compare a given string against a hash string and verify they are the same
      - compareAgainstHash(String password, String )
    verify a given plain-string password match a given username
    in the database
      - verifyLoginAgainstHash(
     */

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
                ssn,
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
        // blank input would not be accepted
       if(username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()){
            return null; 
        }
        //looks up by username
        Customer customer = customerDao.findByUsername(username.trim());
        if (customer == null){
            return null;
        }
        // plain text password check for now. will implement hashed passwords
        boolean isPasswordCorrect = handler.checkHash(password, customer.getPasswordHash());
        if (!Boolean.valueOf(isPasswordCorrect)) {
            return null; //password is wrong
        }

        return customer; //logged in
    }

    //US-03 - saves profile changes
    public boolean updateProfile(Customer customer){
        if(customer == null || customer.getCustomerId() == null){
            return false;
        }
        return customerDao.update(customer);
    }
}
