package com.bankingapp.util.Postgres;

import com.bankingapp.util.Postgres.ConnectionUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.bankingapp.util.Postgres.ConnectionUtil;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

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
    void connectDB() throws SQLException {
        assertDoesNotThrow(() -> ConnectionUtil.getConnection_prop());
        assertNotNull(ConnectionUtil.getConnection_prop());

    }
    @Test
    @DisplayName("Props file is able to be read and parsed correctly")
    void readPropsFile() throws IOException {
        Properties props = new Properties();
        try (FileInputStream file = new FileInputStream("src/main/resources/sqldb.properties")) {
            props.load(file);
        }

        assertNotNull(props.getProperty("CONNECTION_URL"));
        assertNotNull(props.getProperty("CONNECTION_USERNAME"));
        assertNotNull(props.getProperty("CONNECTION_PASSWORD"));
    }

}