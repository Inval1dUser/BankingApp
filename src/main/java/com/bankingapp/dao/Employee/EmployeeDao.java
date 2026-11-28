package com.bankingapp.dao.Employee;

import com.bankingapp.model.Employee;

public interface EmployeeDao {
    Employee findById(Long employeeId);
    Employee findByUsername(String username);
    Employee create(Employee employee);
}
