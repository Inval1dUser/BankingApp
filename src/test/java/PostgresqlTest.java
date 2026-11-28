import com.bankingapp.util.ConnectionUtil;
import org.junit.jupiter.api.Test;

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