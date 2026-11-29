package com.bankingapp.util.MongoDB;

import com.bankingapp.util.MongoDB.MongoConnectionUtil;
import com.bankingapp.util.MongoDB.MongoCollectionHandler;

import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import org.bson.BsonDocument;
import org.bson.BsonInt64;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Connection tests for {@link MongoConnectionUtil}, plus input validation for
 * {@link MongoCollectionHandler}. Requires a reachable cluster.
 */
@DisplayName("MongoDB connection")
public class MongoDBTest {
    private static MongoCollectionHandler handler;
    private static MongoCollection collection;

    /**
     * Pings the cluster defined in mongodb.properties.
     */
    @Test
    @DisplayName("Cluster responds to ping")
    void pingMongoDB() throws IOException {
        MongoClient client = MongoConnectionUtil.getClient();
        Bson command = new BsonDocument("ping", new BsonInt64(1));

        assertDoesNotThrow(
                () -> client.getDatabase("admin").runCommand(command)
        );
    }

    /**
     * {@link MongoConnectionUtil#getClient()} does not throw when creating a client.
     */
    @Test
    @DisplayName("Creating a client does not throw")
    void connectMongoDB() {
        assertDoesNotThrow(
                () -> MongoConnectionUtil.getClient()
        );
    }

    /**
     * {@link MongoCollectionHandler} throws {@link IllegalArgumentException}
     * when given a blank database name.
     */
    @Test
    @DisplayName("Blank database name is rejected")
    void throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            handler = new MongoCollectionHandler("");
        });
    }


}
