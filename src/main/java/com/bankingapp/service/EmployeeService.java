package com.bankingapp.service;

import com.bankingapp.dao.Employee.EmployeeDao;
import com.bankingapp.model.Employee;

public class EmployeeService {
    private final EmployeeDao employeeDao;

    public EmployeeService(EmployeeDao employeeDao){
        this.employeeDao = employeeDao;
    }

    public Employee login(String username, String password){
        // blank input would not be accepted
       if(username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()){
        return null; 
        }
        //looks up by username
        Employee employee = employeeDao.findByUsername(username.trim());
        if (employee == null){
            return null;
        }
        // plain text password check for now. will implement hashed passwords 
        if (!password.equals(employee.getPasswordHash())){
            return null; //password is wrong
        }

        return employee; //logged in
    }

    // optional - just insert employees in the sample_data for now
    public Employee createEmployee(/* ... */) {
        throw new UnsupportedOperationException("optional just put in sample employees for now");
    }

    // used later for notes/wires
    public Employee findById(Long employeeId) {
        if (employeeId == null) {
            return null;
        }
        return employeeDao.findById(employeeId);
    }
}
