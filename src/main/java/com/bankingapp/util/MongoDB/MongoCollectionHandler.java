package com.bankingapp.util.MongoDB;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.io.IOException;

/**
 * Opens a connection to one MongoDB database and hands out its collections.
 * Close it when you're done
 * Collections returned by getCollection() stop working once the handler is closed.
 */
public class MongoCollectionHandler implements AutoCloseable {
    private final MongoClient client;
    private final MongoDatabase database;

    /** Uses the database named by DATABASE_NAME in mongodb.properties. */
    public MongoCollectionHandler() throws IOException {
        this(MongoConnectionUtil.getDatabaseName());
    }

    public MongoCollectionHandler(String databaseName) throws IOException {
        // Validate before opening a connection, so a bad name doesn't leak a client.
        if (databaseName == null || databaseName.isBlank()) {
            throw new IllegalArgumentException("databaseName must not be blank");
        }
        this.client = MongoConnectionUtil.getClient();
        this.database = client.getDatabase(databaseName);
    }

    public MongoCollection<Document> getCollection(String collectionName) {
        if (collectionName == null || collectionName.isBlank()) {
            throw new IllegalArgumentException("collectionName must not be blank");
        }
        return database.getCollection(collectionName);
    }

    @Override
    public void close() {
        client.close();
    }
}
