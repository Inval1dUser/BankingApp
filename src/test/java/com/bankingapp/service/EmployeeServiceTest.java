package com.bankingapp.service;

import com.bankingapp.dao.Employee.EmployeeDao;
import com.bankingapp.dao.Employee.EmployeeDaoImpl;

import com.bankingapp.model.Employee;
import com.bankingapp.util.Postgres.ConnectionUtil;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeServiceTest {
    private final static EmployeeDao dao = new EmployeeDaoImpl();
    private final static EmployeeService service = new EmployeeService(dao);

    /// a new, unsaved employee holding a plain-text password
    private static Employee getDefaultEmployee() {
        return new Employee(
                null,                                // createdAt (set by the database)
                "testPassword123",                   // passwordHash (not hashed yet)
                "testemployee" + UUID.randomUUID(),  // username (must be unique)
                "Employee",                          // lastName
                LocalDate.of(1990, 1, 15),           // dateOfBirth
                null,                                // employeeId (set by the database)
                "Test"                               // firstName
        );
    }

    @Test
    @Order(2)
    void login() {
        /** sudo-code
         * take existing employee username (empUser) and password (empPass)
         * run database query
         *
         * create employee object (emp1)
         * assertNotNull(emp1)
         *
         * create employee login (empLogin)
         * tests
         *      assertNotNull(empLogin)
         *      assertNull(login(null, empPass))
         *      assertNull(login(empUser, null))
         *      assertEquals(empUser, empLogin.getUser)
         *      assertNotEquals(empPass, empPass) // for when password hashing is implimented
         *
         */
        String empUser = "rgreen";
        String empPass = "hash_rachel";

        EmployeeService service = new EmployeeService(dao);
        Employee empLogin = service.login(empUser, empPass);

        assertNotNull(empLogin);

        HashStringHandler handler = new HashStringHandler();
        String storedHash = empLogin.getPasswordHash();

        assertAll(
                () -> assertNotEquals(empPass, storedHash), // stored value is not plain text
                () -> assertTrue(handler.checkHash(empPass, storedHash)),
                () -> assertNull(service.login(empUser, "wrongPassword")),
                () -> assertNull(service.login(empUser, storedHash)), // the hash itself is not a password
                () -> assertNull(service.login(null, empPass)),
                () -> assertNull(service.login(empUser, null)),
                () -> assertNull(service.login(null, null)),
                () -> assertEquals(empUser, empLogin.getUsername())
        );

    }

    @ParameterizedTest
    @CsvSource({
            "rgreen, hash_rachel", // sample employees from sample_data.sql
            "jlee, hash_jordan"
    })
    @Order(1)
    void employeeIsInDatabase(String empUser, String empPass) throws SQLException {
        /** sudo-code
         * run query in database for the stored hash of empUser
         * assertTrue(checkHash(empPass, storedHash))
         */
        String sql = "SELECT password_hash FROM employees WHERE username = ?";
        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, empUser);

            try (ResultSet rs = stmt.executeQuery()) {
                assertTrue(rs.next(), "Expected user to exist");
                assertTrue(new HashStringHandler().checkHash(empPass, rs.getString("password_hash")));
            }
        }
    }

    @Test
    void createEmployee() throws SQLException {
        /** sudo-code
         * create new default employee object (testEmp)
         * assertNotNull(testEmp)
         *
         * create new employee obj (emp1) as emp1 = createEmployee(testEmp)
         * assertNotNull(emp1)
         *
         * check if unique employee fields match between testEmp
         * (only one field right now, but add more in the future if needed)
         *
         * fill in assertAll with necessary tests
         * assertAll(
         *      .
         *      .
         *      .
         *      .
         *  )
         * check if emp1 is in database with employeedao.findbyId(emp1)
         *
         * safe delete emp1
         */
        Employee testEmp = getDefaultEmployee();
        assertNotNull(testEmp);

        String password = testEmp.getPasswordHash(); // still plain text here

        try {
            Employee emp1 = service.createEmployee(testEmp.getUsername(), password,
                    testEmp.getFirstName(), testEmp.getLastName(), testEmp.getDateOfBirth());
            assertNotNull(emp1);

            Employee stored = dao.findById(emp1.getEmployeeId());
            assertNotNull(stored);

            assertAll(
                    () -> assertEquals(testEmp.getUsername(), stored.getUsername()),
                    () -> assertEquals(testEmp.getFirstName(), stored.getFirstName()),
                    () -> assertEquals(testEmp.getLastName(), stored.getLastName()),
                    () -> assertEquals(testEmp.getDateOfBirth(), stored.getDateOfBirth()),
                    // password is stored hashed and works for login
                    () -> assertNotEquals(password, stored.getPasswordHash()),
                    () -> assertNotNull(service.login(testEmp.getUsername(), password)),
                    // invalid input is rejected
                    () -> assertThrows(IllegalArgumentException.class, () -> service.createEmployee(
                            "testemployee" + UUID.randomUUID(), null, "Test", "Employee", null)),
                    () -> assertThrows(IllegalArgumentException.class, () -> service.createEmployee(
                            "testemployee" + UUID.randomUUID(), password, null, "Employee", null)),
                    () -> assertThrows(IllegalArgumentException.class, () -> service.createEmployee(
                            testEmp.getUsername(), password, "Test", "Employee", null)) // username taken
            );
        } finally {
            deleteFromEmployeesByUsername(testEmp.getUsername());
        }
    }

    void deleteFromEmployeesByUsername(String username) throws SQLException {
        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM employees WHERE username = ?")) {
            ps.setString(1, username);
            ps.executeUpdate();
        }
    }

}
