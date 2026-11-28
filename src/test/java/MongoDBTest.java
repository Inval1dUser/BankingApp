import com.bankingapp.util.Postgres.ConnectionUtil;
import com.bankingapp.util.MongoDB.MongoConnectionUtil;
import com.mongodb.MongoException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;


public class MongoDBTest {
    /// Test for MongoConnectionUtil.getClient()
    ///
    @Test
    void connectMongoDB() {
        assertDoesNotThrow(
                () -> MongoConnectionUtil.getClient()
        );
    }
}
