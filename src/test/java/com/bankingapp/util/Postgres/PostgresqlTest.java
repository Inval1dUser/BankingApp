package com.bankingapp.util.Postgres;

import com.bankingapp.util.Postgres.ConnectionUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.bankingapp.util.Postgres.ConnectionUtil;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/**
 * Connection test for {@link ConnectionUtil}. Requires a reachable PostgreSQL server.
 */
@DisplayName("PostgreSQL connection")
class PostgresqlTest {
    private Connection connection;

    /**
     * {@code ConnectionUtil.getConnection_prop()} does not throw.
     */
    @Test
    @DisplayName("Connecting with the properties file does not throw")
    void connectDB() {

        assertDoesNotThrow(
                () -> ConnectionUtil.getConnection_prop()
        );
    }

}