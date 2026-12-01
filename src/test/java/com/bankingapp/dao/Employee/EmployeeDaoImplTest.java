package com.bankingapp.dao.Employee;

import com.bankingapp.model.Employee;
import com.bankingapp.model.Transaction;
import com.bankingapp.util.Postgres.ConnectionUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import java.security.SecureRandom;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeDaoImplTest {
    EmployeeDao empDao = new EmployeeDaoImpl();
    private static SecureRandom secureRand = new SecureRandom();

    private static Employee getDefaultEmployee() {
        return new Employee(
                null,                          // createdAt (set by the database)
                "hash_test",                   // passwordHash
                "testemployee" + String.valueOf(secureRand.nextDouble(100000)), // 0 to 100000 username (must be unique)
                "Employee",                    // lastName
                LocalDate.of(1990, 1, 15),     // dateOfBirth
                null,                          // employeeId (set by the database)
                "Test"                         // firstName
        );
    }

    private Set<Long> idsFor(String lastName) {
        return new HashSet<>(empDao.listByLastName(lastName));
    }

    @Test
    @Order(1) //runs first to ensure safety for use in following tests
    void create() throws SQLException {
        Employee employee = getDefaultEmployee(), e1;
        Set<Long> before = idsFor(employee.getLastName());
        //create
        try {
            e1 = empDao.create(employee);

            assertNotNull(e1);

            //check that another id was added
            Set<Long> after = idsFor(employee.getLastName());
            after.removeAll(before);
            assertEquals(1, after.size());
        } finally {
            //safely remove even if assertion fails
            deleteFromEmployeesSince(employee.getLastName(), before);
        }
    }

    private void deleteFromEmployeesSince(String username, Set<Long> before) throws SQLException {
        Set<Long> added = idsFor(username);
        added.removeAll(before);

        try (Connection conn = ConnectionUtil.getConnection_prop();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM employees WHERE employee_id = ?")) {
            for (Long id : added) {
                ps.setLong(1, id);
                ps.executeUpdate();
                }
            }
        }

    @Test
    @DisplayName("")
    void findById() throws SQLException, NullPointerException{
        Employee employee = getDefaultEmployee(), e1, retrieved;
        Set<Long> before = idsFor(employee.getLastName());
        try {
            // create an employee with a rand id
            e1 = empDao.create(employee);

            Set<Long> after = idsFor(employee.getLastName());
            after.removeAll(before);
            // retrieve an object matching e1's ID
            retrieved = empDao.findById(e1.getEmployeeId());
            //check that method returns an e1 id
            assertNotNull(retrieved);

            assertAll(
                    // check that the retrieved object username (unique) matches the username of the initial object
                    () -> assertEquals(retrieved.getEmployeeId(), e1.getEmployeeId()),
                    () -> assertEquals(retrieved.getUsername(), employee.getUsername())
            );
        } finally {
            deleteFromEmployeesSince(employee.getLastName(), before);
        }
    }

    @Test
    void findByUsername() throws SQLException{
        // create new default object
        Employee employee = getDefaultEmployee(), e1, retreived;
        Set<Long> before = idsFor(employee.getLastName());

        try {
            // insert into database and get back e1
            e1 = empDao.create(employee);
            assertNotNull(e1);

            Set<Long> after = idsFor(employee.getLastName());
            after.removeAll(before);
            // retrieve object e2 using findByUsername(e1)
            retreived = empDao.findByUsername(e1.getUsername());
            assertNotNull(retreived);

            assertAll(
                    () -> assertEquals(e1.getEmployeeId(), retreived.getEmployeeId()),
                    () -> assertEquals(retreived.getUsername(), employee.getUsername()),
                    () -> assertEquals(retreived.getUsername(), e1.getUsername())
            );

            /** sudo code
             * tests to run
             *  is e1 notNull - done
             *  is e2 notNull - done
             *  does e2.ID = e1.ID
             *  does e2.username = default.username
             *  does e2.username = e1.username
             *
             *  no need to check equality between e1 and default due to
             *  transitive nature of assertions 2-4
             */
        } finally {
            // safe delete in 'finally' block
            deleteFromEmployeesSince(employee.getLastName(), before);
        }
        // end
    }
}