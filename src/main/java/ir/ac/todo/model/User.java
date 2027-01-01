package ir.ac.todo.model;

import java.util.UUID;

public class User {
    private final String id;
    private final String username;
    private final String passwordHash;

    public User(String username, String passwordHash) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Username cannot be empty");
        if (passwordHash == null || passwordHash.isBlank()) throw new IllegalArgumentException("Password cannot be empty");
        this.id = UUID.randomUUID().toString();
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
}
