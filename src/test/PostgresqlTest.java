import org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import com.bankingapp.util.ConnectionUtil;
import com.mongodb.internal.VisibleForTesting;
import org.junit.jupiter.api.Test;
import java.sql.Connection;

class PostregresqlTest {
    private Connection connection;

    /// Test for getConnection_prop
    @test
    void connectDB() {

        connection = ConnectionUtil.getConnection_prop();

        assertDoes
    }

}