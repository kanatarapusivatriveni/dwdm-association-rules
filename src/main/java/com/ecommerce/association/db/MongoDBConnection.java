package com.ecommerce.association.db;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class MongoDBConnection {
    private static final String DEFAULT_URI = "mongodb://localhost:27017";
    private static final String DEFAULT_DB = "ecommerceDB";

    private static MongoClient mongoClient;
    private static MongoDatabase database;

    // Lazily create client & database. Uses env vars if present.
    public static synchronized MongoDatabase getDatabase() {
        if (mongoClient == null) {
            String uri = System.getenv().getOrDefault("MONGODB_URI", DEFAULT_URI);
            String dbName = System.getenv().getOrDefault("MONGODB_DB", DEFAULT_DB);
            mongoClient = MongoClients.create(uri);
            database = mongoClient.getDatabase(dbName);

            // Optional: add shutdown hook to close client
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                if (mongoClient != null) {
                    mongoClient.close();
                }
            }));
        }
        return database;
    }

    public static synchronized void close() {
        if (mongoClient != null) {
            mongoClient.close();
            mongoClient = null;
            database = null;
        }
    }

    // Simple ping check
    public static boolean ping() {
        try {
            Document result = getDatabase().runCommand(new Document("ping", 1));
            Object ok = result.get("ok");
            if (ok instanceof Number) {
                return ((Number) ok).intValue() == 1;
            }
            return "1".equals(String.valueOf(ok));
        } catch (Exception e) {
            return false;
        }
    }
}

