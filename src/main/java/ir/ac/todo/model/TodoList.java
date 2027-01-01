package ir.ac.todo.model;

import java.time.Instant;
import java.util.UUID;

public class TodoList {
    private final String id;
    private final String ownerId;
    private String name;
    private final Instant createdAt;

    public TodoList(String name, String ownerId) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("List name cannot be empty");
        if (ownerId == null || ownerId.isBlank()) throw new IllegalArgumentException("Owner ID cannot be empty");
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.ownerId = ownerId;
        this.createdAt = Instant.now();
    }

    public void rename(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("List name cannot be empty");
        this.name = name;
    }

    public String getId() { return id; }
    public String getOwnerId() { return ownerId; }
    public String getName() { return name; }
    public Instant getCreatedAt() { return createdAt; }
}
