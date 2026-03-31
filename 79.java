import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;

import java.util.HashMap;
import java.util.Map;

public class Authenticator {
    private static final String MONGO_URI = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "mydatabase";
    private static final String COLLECTION_NAME = "users";
    private static final int MAX_FAILED_ATTEMPTS = 3;

    private final MongoClient mongoClient;
    private final MongoDatabase database;
    private final MongoCollection<Document> collection;
    private final Map<String, Integer> failedAttempts;

    public Authenticator() {
        mongoClient = MongoClients.create(MONGO_URI);
        database = mongoClient.getDatabase(DATABASE_NAME);
        collection = database.getCollection(COLLECTION_NAME);
        failedAttempts = new HashMap<>();
    }

    public boolean authenticate(String username, String password) {
        Document user = collection.find(Filters.eq("username", username)).first();
        if (user == null) {
            return false;
        }

        String storedPassword = user.getString("password");
        if (!password.equals(storedPassword)) {
            failedAttempts.put(username, failedAttempts.getOrDefault(username, 0) + 1);
            if (failedAttempts.get(username) >= MAX_FAILED_ATTEMPTS) {
                // lock account or take other actions
            }
            return false;
        }

        failedAttempts.remove(username);
        return true;
    }

    public void close() {
        mongoClient.close();
    }
}
import java.util.Scanner;

public class AuthenticatorExample {
    public static void main(String[] args) {
        Authenticator authenticator = new Authenticator();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("Enter username: ");
            String username = scanner.nextLine();
            System.out.print("Enter password: ");
            String password = scanner.nextLine();

            if (authenticator.authenticate(username, password)) {
                System.out.println("Authentication successful!");
            } else {
                System.out.println("Authentication failed!");
            }
        }
    }
}
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class MongoDBInitializer {
    public static void init() {
        MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017");
        MongoDatabase database = mongoClient.getDatabase("mydatabase");
        // ...
    }
}