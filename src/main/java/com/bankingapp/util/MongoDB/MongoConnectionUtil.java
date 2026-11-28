package com.bankingapp.util.MongoDB;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class MongoConnectionUtil {
    private static Properties props;
    private static String url;
    // Caller owns the returned client and must close it (e.g. try-with-resources).
    public static MongoClient getClient() throws IOException {
        try (FileInputStream file = new FileInputStream("src/main/resources/mongodb.properties")) {
            props = new Properties();
            props.load(file);
            url = props.getProperty("CONNECTION_URL");
            if (url == null || url.isBlank()) {
                throw new IOException("CONNECTION_URL missing from mongodb.properties");
            }
            return MongoClients.create(url);
        }
    }

    public static void closeConnection() {

    }
}
