import com.bankingapp.util.Postgres.ConnectionUtil;
import org.junit.jupiter.api.Test;

import com.bankingapp.util.Postgres.ConnectionUtil;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class PostgresqlTest {
    private Connection connection;

    /// Test for getConnection_prop
    @Test
    void connectDB() {

        assertDoesNotThrow(
                () -> ConnectionUtil.getConnection_prop()
        );
    }

}