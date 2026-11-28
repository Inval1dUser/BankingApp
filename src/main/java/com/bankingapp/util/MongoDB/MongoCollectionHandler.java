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
    public static final String DEFAULT_DATABASE = "BankingDB";

    private final MongoClient client;
    private final MongoDatabase database;

    public MongoCollectionHandler() throws IOException {
        this(DEFAULT_DATABASE);
    }

    public MongoCollectionHandler(String databaseName) throws IOException {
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
