public class User {
    private String username;
    private String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class MongoDBConnection {

    private static final String URI = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "userdb";
    private static final String COLLECTION_NAME = "users";

    private MongoClient mongoClient;
    private MongoDatabase database;
    private MongoCollection<Document> collection;

    public MongoDBConnection() {
        mongoClient = MongoClients.create(URI);
        database = mongoClient.getDatabase(DATABASE_NAME);
        collection = database.getCollection(COLLECTION_NAME);
    }

    public MongoCollection<Document> getCollection() {
        return collection;
    }

    public void close() {
        mongoClient.close();
    }
}
import com.mongodb.client.MongoCollection;
import org.bson.Document;

import java.util.HashMap;
import java.util.Map;

public class AuthenticationService {

    private MongoCollection<Document> collection;
    private Map<String, Integer> failedLoginAttempts;

    public AuthenticationService(MongoDBConnection mongoDBConnection) {
        this.collection = mongoDBConnection.getCollection();
        this.failedLoginAttempts = new HashMap<>();
    }

    public boolean authenticate(String username, String password) {
        Document userDoc = collection.find(new Document("username", username)).first();
        if (userDoc != null && userDoc.getString("password").equals(password)) {
            failedLoginAttempts.remove(username);
            return true;
        } else {
            failedLoginAttempts.put(username, failedLoginAttempts.getOrDefault(username, 0) + 1);
            return false;
        }
    }

    public int getFailedLoginAttempts(String username) {
        return failedLoginAttempts.getOrDefault(username, 0);
    }
}
public class Main {

    public static void main(String[] args) {
        MongoDBConnection mongoDBConnection = new MongoDBConnection();
        AuthenticationService authenticationService = new AuthenticationService(mongoDBConnection);

        // Example users
        mongoDBConnection.getCollection().insertOne(new Document("username", "user1").append("password", "password1"));
        mongoDBConnection.getCollection().insertOne(new Document("username", "user2").append("password", "password2"));

        // Authentication attempts
        System.out.println(authenticationService.authenticate("user1", "password1")); // true
        System.out.println(authenticationService.authenticate("user1", "wrongpassword")); // false
        System.out.println(authenticationService.getFailedLoginAttempts("user1")); // 1

        System.out.println(authenticationService.authenticate("user2", "password2")); // true
        System.out.println(authenticationService.authenticate("user2", "wrongpassword")); // false
        System.out.println(authenticationService.getFailedLoginAttempts("user2")); // 1

        mongoDBConnection.close();
    }
}