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

import static org.junit.jupiter.api.Assertions.*;

class EmployeeServiceTest {
    private static EmployeeDao dao = new EmployeeDaoImpl();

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

        hashStringHandler handler = new hashStringHandler();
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
                assertTrue(new hashStringHandler().checkHash(empPass, rs.getString("password_hash")));
            }
        }
    }

    @Test
    void createEmployee() {

    }
}