package com.bankingapp.dao.Customer;

import com.bankingapp.model.Customer;

public interface CustomerDao {
    Customer create(Customer customer);
    Customer findById(Long customerId);
    Customer findByUsername(String username);
    boolean update(Customer customer);
}