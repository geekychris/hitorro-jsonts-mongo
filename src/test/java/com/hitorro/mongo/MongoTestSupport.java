package com.hitorro.mongo;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.bson.Document;
import org.junit.jupiter.api.Assumptions;

import java.util.concurrent.TimeUnit;

/**
 * Lets MongoDB integration tests skip (instead of fail) when no server is reachable.
 * Set -Dmongo.required=true to turn the skip into a failure.
 */
public final class MongoTestSupport {
    public static final String URI = "mongodb://localhost:27017";
    private static Boolean cached;

    private MongoTestSupport() {}

    public static boolean available(String uri, int timeoutMillis) {
        try (MongoClient c = MongoClients.create(MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(uri))
                .applyToClusterSettings(b -> b.serverSelectionTimeout(timeoutMillis, TimeUnit.MILLISECONDS))
                .applyToSocketSettings(b -> b.connectTimeout(timeoutMillis, TimeUnit.MILLISECONDS))
                .build())) {
            c.getDatabase("admin").runCommand(new Document("ping", 1));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static synchronized boolean available() {
        if (cached == null) {
            cached = available(URI, 1500);
        }
        return cached;
    }

    public static void assumeAvailable() {
        if (Boolean.getBoolean("mongo.required")) {
            if (!available()) {
                throw new IllegalStateException("MongoDB required (mongo.required=true) but not reachable at " + URI);
            }
            return;
        }
        Assumptions.assumeTrue(available(), "MongoDB not reachable at " + URI + "; skipping integration test");
    }
}
