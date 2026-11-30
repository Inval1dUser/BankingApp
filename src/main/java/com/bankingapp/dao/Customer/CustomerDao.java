package com.bankingapp.dao.Customer;

import com.bankingapp.model.Customer;

import java.sql.SQLException;

public interface CustomerDao {
    Customer create(Customer customer) throws SQLException;
    Customer findById(Long customerId);
    Customer findByUsername(String username);
    boolean update(Customer customer);
}