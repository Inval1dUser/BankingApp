package com.bankingapp.service;

import com.bankingapp.dao.Employee.EmployeeDao;
import com.bankingapp.model.Employee;

import java.time.LocalDate;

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

    // optional - creates an employee account with a hashed password
    public Employee createEmployee(String username, String password,
                                   String firstName, String lastName,
                                   LocalDate dateOfBirth) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required.");
        }
        if (firstName == null || firstName.trim().isEmpty() || lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("First and last name are required.");
        }
        if (employeeDao.findByUsername(username.trim()) != null) {
            throw new IllegalArgumentException("Username '" + username.trim() + "' is already taken.");
        }

        Employee employee = new Employee(
                null,                               // createdAt (set by the database)
                handler.convertToArgon2(password),  // stored in hashed form
                username.trim(),
                lastName.trim(),
                dateOfBirth,
                null,                               // employeeId (set by the database)
                firstName.trim()
        );

        Employee saved = employeeDao.create(employee);
        if (saved == null) {
            throw new IllegalStateException("Could not save the employee.");
        }
        return saved;
    }

    // used later for notes/wires
    public Employee findById(Long employeeId) {
        if (employeeId == null) {
            return null;
        }
        return employeeDao.findById(employeeId);
    }
}
