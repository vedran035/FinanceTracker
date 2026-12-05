package financeapp;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

/** Jedna zajednička veza prema bazi (Singleton). */
public class MongoDBConnection {
    private static final String URI = System.getProperty("mongo.uri", "mongodb://localhost:27028");
    private static final String DB_NAME = "financeTrackerDB";
    private static MongoClient client;

    public static synchronized MongoDatabase getDatabase() {
        if (client == null) {
            client = MongoClients.create(URI);
        }
        return client.getDatabase(DB_NAME);
    }
}
