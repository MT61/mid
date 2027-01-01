package ir.ac.todo.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class Task {
    private final String id;
    private final String listId;
    private String title;
    private String description;
    private LocalDate dueDate;
    private Priority priority;
    private TaskStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    public Task(String title, String description, LocalDate dueDate, Priority priority, String listId) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Task title cannot be empty");
        if (listId == null || listId.isBlank()) throw new IllegalArgumentException("List ID cannot be empty");
        this.id = UUID.randomUUID().toString();
        this.listId = listId;
        this.title = title;
        this.description = description == null ? "" : description;
        this.dueDate = dueDate;
        this.priority = priority == null ? Priority.MEDIUM : priority;
        this.status = TaskStatus.PENDING;
        this.createdAt = Instant.now();
        this.updatedAt = createdAt;
    }

    public void update(String title, String description, LocalDate dueDate, Priority priority) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Task title cannot be empty");
        this.title = title;
        this.description = description == null ? "" : description;
        this.dueDate = dueDate;
        this.priority = priority == null ? Priority.MEDIUM : priority;
        this.updatedAt = Instant.now();
    }

    public void setStatus(TaskStatus status) {
        if (status == null) throw new IllegalArgumentException("Status cannot be null");
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public boolean isOverdue() {
        return dueDate != null && dueDate.isBefore(LocalDate.now()) && status != TaskStatus.COMPLETED;
    }

    public String getId() { return id; }
    public String getListId() { return listId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDate getDueDate() { return dueDate; }
    public Priority getPriority() { return priority; }
    public TaskStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
