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
            if(username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty() ||
                firstName == null || firstName.trim().isEmpty() || lastName == null || lastName.trim().isEmpty()){
                    return null;
                }
            if(customerDao.findByUsername(username.trim())!= null){
                return null;
            }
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

            return customerDao.create(customer);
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
