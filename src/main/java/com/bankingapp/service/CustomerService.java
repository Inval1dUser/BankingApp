package com.bankingapp.service;

import com.bankingapp.dao.Customer.CustomerDao;
import com.bankingapp.model.Customer;

import java.sql.SQLException;
import java.time.LocalDate;

public class CustomerService {
    private final CustomerDao customerDao;

    public CustomerService(CustomerDao customerDao){
        this.customerDao = customerDao;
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
                return null;
            }
            ssn = digits.substring(0, 3) + "-" + digits.substring(3, 5) + "-" + digits.substring(5);

            Customer customer = new Customer(
                null,
                lastName.trim(),
                firstName.trim(),
                dateOfBirth,
                username.trim(),
                password, //plain text for now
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
        if (!password.equals(customer.getPasswordHash())){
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
