package com.bankingapp.util.MongoDB;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class MongoConnectionUtil {
    private static final String PROPS_PATH = "src/main/resources/mongodb.properties";

    // Caller owns the returned client and must close it (e.g. try-with-resources).
    public static MongoClient getClient() throws IOException {
        return MongoClients.create(getRequiredProperty("CONNECTION_URL"));
    }

    /** The database name from DATABASE_NAME in mongodb.properties. */
    public static String getDatabaseName() throws IOException {
        return getRequiredProperty("DATABASE_NAME");
    }

    private static String getRequiredProperty(String key) throws IOException {
        try (FileInputStream file = new FileInputStream(PROPS_PATH)) {
            Properties props = new Properties();
            props.load(file);
            String value = props.getProperty(key);
            if (value == null || value.isBlank()) {
                throw new IOException(key + " missing from mongodb.properties");
            }
            return value.trim();
        }
    }
}
