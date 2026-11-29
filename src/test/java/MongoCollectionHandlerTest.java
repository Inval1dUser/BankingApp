import com.bankingapp.util.MongoDB.MongoCollectionHandler;
import com.bankingapp.util.MongoDB.MongoConnectionUtil;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/// Tests for MongoCollectionHandler. These connect to the real cluster but are
/// read-only: nothing is inserted, changed, or deleted.
public class MongoCollectionHandlerTest {

    /// Default constructor targets DATABASE_NAME from mongodb.properties.
    @Test
    void defaultConstructorUsesConfiguredDatabase() throws IOException {
        try (MongoCollectionHandler handler = new MongoCollectionHandler()) {
            MongoCollection<Document> notes = handler.getCollection("accountNotes");
            assertEquals(MongoConnectionUtil.getDatabaseName(), notes.getNamespace().getDatabaseName());
            assertEquals("accountNotes", notes.getNamespace().getCollectionName());
        }
    }

    /// Constructor with a name targets that database instead.
    @Test
    void customDatabaseName() throws IOException {
        try (MongoCollectionHandler handler = new MongoCollectionHandler("someOtherDB")) {
            assertEquals("someOtherDB",
                    handler.getCollection("anything").getNamespace().getDatabaseName());
        }
    }

    /// The returned collection actually reaches the server.
    @Test
    void getCollectionCanReadFromServer() throws IOException {
        try (MongoCollectionHandler handler = new MongoCollectionHandler()) {
            assertDoesNotThrow(() -> handler.getCollection("activityLogs").countDocuments());
        }
    }

    /// Null or blank collection names are rejected.
    @Test
    void blankCollectionNameThrows() throws IOException {
        try (MongoCollectionHandler handler = new MongoCollectionHandler()) {
            assertThrows(IllegalArgumentException.class, () -> handler.getCollection(null));
            assertThrows(IllegalArgumentException.class, () -> handler.getCollection(""));
            assertThrows(IllegalArgumentException.class, () -> handler.getCollection("   "));
        }
    }

    /// After close(), collections from this handler can no longer be used.
    @Test
    void collectionUnusableAfterClose() throws IOException {
        MongoCollectionHandler handler = new MongoCollectionHandler();
        MongoCollection<Document> notes = handler.getCollection("accountNotes");
        handler.close();
        assertThrows(IllegalStateException.class, notes::countDocuments);
    }
}
