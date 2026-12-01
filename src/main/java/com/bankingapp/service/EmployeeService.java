package com.bankingapp.service;

import com.bankingapp.dao.Employee.EmployeeDao;
import com.bankingapp.model.Employee;

public class EmployeeService {
    private final EmployeeDao employeeDao;
    private hashStringHandler handler = new hashStringHandler();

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

        // compare the entered password against the stored Argon2 hash
        boolean isPasswordCorrect = handler.checkHash(password, employee.getPasswordHash());
        if (!Boolean.valueOf(isPasswordCorrect)) {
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
