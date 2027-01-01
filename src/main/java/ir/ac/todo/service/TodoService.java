
package ir.ac.todo.service;

import ir.ac.todo.model.*;
import ir.ac.todo.repository.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class TodoService {

    private final ListRepository lists;
    private final TaskRepository tasks;

    public TodoService(ListRepository lists, TaskRepository tasks) {
        this.lists = Objects.requireNonNull(lists);
        this.tasks = Objects.requireNonNull(tasks);
    }

    // --------------------------------------------------
    // LIST OPERATIONS
    // --------------------------------------------------

    public TodoList createList(String ownerId, String name) {
        if (ownerId == null || ownerId.isBlank()) {
            throw new IllegalArgumentException("Owner ID is required");
        }

        String normalizedName = requiredTrimmed(
                name, 1, 40, "List name"
        );

        if (lists.existsByName(ownerId, normalizedName)) {
            throw new IllegalArgumentException(
                    "A list with this name already exists"
            );
        }

        TodoList list = new TodoList(normalizedName, ownerId);
        lists.save(list);

        return list;
    }

    public List<ListSummary> getLists(String ownerId) {
        return lists.findAllByOwner(ownerId)
                .stream()
                .map(list -> {
                    long pendingCount = tasks.findByList(list.getId())
                            .stream()
                            .filter(task ->
                                    task.getStatus() == TaskStatus.PENDING
                            )
                            .count();

                    return new ListSummary(list, pendingCount);
                })
                .collect(Collectors.toList());
    }

    public void deleteList(String ownerId, String listId) {
        TodoList list = ownedList(ownerId, listId);

        if (!tasks.findByList(list.getId()).isEmpty()) {
            throw new IllegalStateException(
                    "Only an empty list can be deleted"
            );
        }

        lists.delete(list.getId());
    }

    // --------------------------------------------------
    // TASK OPERATIONS
    // --------------------------------------------------

    // Backward-compatible overload without description
    public Task addTask(
            String ownerId,
            String listId,
            String title,
            Priority priority,
            LocalDate dueDate
    ) {
        return addTask(
                ownerId,
                listId,
                title,
                "",
                priority,
                dueDate
        );
    }

    // Full version with description
    public Task addTask(
            String ownerId,
            String listId,
            String title,
            String description,
            Priority priority,
            LocalDate dueDate
    ) {
        TodoList list = ownedList(ownerId, listId);

        Task task = new Task(
                requiredTrimmed(title, 1, 80, "Task title"),
                description,
                dueDate,
                priority,
                list.getId()
        );

        tasks.save(task);

        return task;
    }

    public List<Task> getTasks(String ownerId, String listId) {
        TodoList list = ownedList(ownerId, listId);

        return tasks.findByList(list.getId());
    }

    // Backward-compatible overload without description
    // Preserves the existing description
    public void updateTask(
            String ownerId,
            String taskId,
            String title,
            Priority priority,
            LocalDate dueDate
    ) {
        Task existingTask = ownedTask(ownerId, taskId);

        updateTask(
                ownerId,
                taskId,
                title,
                existingTask.getDescription(),
                priority,
                dueDate
        );
    }

    // Full version with description
    public void updateTask(
            String ownerId,
            String taskId,
            String title,
            String description,
            Priority priority,
            LocalDate dueDate
    ) {
        Task task = ownedTask(ownerId, taskId);

        if (task.getStatus() == TaskStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Completed tasks cannot be edited"
            );
        }

        task.update(
                requiredTrimmed(title, 1, 80, "Task title"),
                description,
                dueDate,
                priority
        );

        tasks.save(task);
    }

    public void toggleTask(
            String ownerId,
            String taskId,
            TaskStatus next
    ) {
        Task task = ownedTask(ownerId, taskId);
        task.setStatus(next);

        tasks.save(task);
    }

    public void deleteTask(String ownerId, String taskId) {
        ownedTask(ownerId, taskId);

        tasks.delete(taskId);
    }

    // --------------------------------------------------
    // OVERDUE TASKS
    // --------------------------------------------------

    public List<OverdueTask> overdue(String ownerId) {
        Map<String, String> listNames = lists.findAllByOwner(ownerId)
                .stream()
                .collect(Collectors.toMap(
                        TodoList::getId,
                        TodoList::getName
                ));

        return tasks.findAllByOwner(ownerId)
                .stream()
                .filter(Task::isOverdue)
                .sorted(
                        Comparator.comparing(Task::getDueDate)
                                .thenComparing(Task::getId)
                )
                .map(task -> new OverdueTask(
                        task,
                        listNames.get(task.getListId())
                ))
                .collect(Collectors.toList());
    }

    // --------------------------------------------------
    // OWNERSHIP VALIDATION
    // --------------------------------------------------

    private TodoList ownedList(String ownerId, String listId) {
        if (ownerId == null || listId == null) {
            throw new NoSuchElementException("Not found");
        }

        return lists.findById(listId, ownerId)
                .orElseThrow(() ->
                        new NoSuchElementException("Not found")
                );
    }

    private Task ownedTask(String ownerId, String taskId) {
        if (ownerId == null || taskId == null) {
            throw new NoSuchElementException("Not found");
        }

        return tasks.findOwned(taskId, ownerId)
                .orElseThrow(() ->
                        new NoSuchElementException("Not found")
                );
    }

    // --------------------------------------------------
    // INPUT VALIDATION
    // --------------------------------------------------

    private String requiredTrimmed(
            String value,
            int min,
            int max,
            String label
    ) {
        if (value == null) {
            throw new IllegalArgumentException(
                    label + " is required"
            );
        }

        String normalized = value.trim();

        if (normalized.length() < min ||
                normalized.length() > max) {
            throw new IllegalArgumentException(
                    label + " must contain " +
                    min + " to " + max + " characters"
            );
        }

        return normalized;
    }

    // --------------------------------------------------
    // DATA TRANSFER RECORDS
    // --------------------------------------------------

    public record ListSummary(
            TodoList list,
            long pendingCount
    ) {}

    public record OverdueTask(
            Task task,
            String listName
    ) {}
}
