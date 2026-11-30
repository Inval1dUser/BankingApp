package com.bankingapp.dao.Employee;

import com.bankingapp.model.Employee;

import java.util.List;

public interface EmployeeDao {
    Employee findById(Long employeeId);
    Employee findByUsername(String username);
    Employee create(Employee employee);
    List<Long> listByLastName(String lastName);
}
