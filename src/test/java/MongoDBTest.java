import com.bankingapp.util.MongoDB.MongoConnectionUtil;
import com.bankingapp.util.MongoDB.MongoCollectionHandler;

import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import org.bson.BsonDocument;
import org.bson.BsonInt64;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

public class MongoDBTest {
    private static MongoCollectionHandler handler;
    private static MongoCollection collection;

    /** Ping MongoDB database defined in props file
     */
    @Test
    void pingMongoDB() throws IOException {
        MongoClient client = MongoConnectionUtil.getClient();
        Bson command = new BsonDocument("ping", new BsonInt64(1));
        Document commandResult = client.getDatabase(MongoConnectionUtil.getDatabaseName()).runCommand(command);
    }

    /** Test for MongoConnectionUtil.getClient()
     *
     * assert that the MongoDB connection handler
     * does not throw anything when initiated
     **/
    @Test
    void connectMongoDB() {
        assertDoesNotThrow(
                () -> MongoConnectionUtil.getClient()
        );
    }

    /** Test MongoCollectionHandler for throws IllegalArgumentException
     *
     * assert that MongoCollectionHandler throws an IllegalArgumentException
     * when given an invalid databaseName param
    **/
    @Test
    void throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            handler = new MongoCollectionHandler("");
        });
    }


}
