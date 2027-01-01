package ir.ac.todo.repository;
import ir.ac.todo.model.Task;
import java.util.List;
import java.util.Optional;
public interface TaskRepository {
    /** Save a task. */
    void save(Task task);
    /** Find only if task belongs to a list owned by ownerId. */
    Optional<Task> findOwned(String taskId, String ownerId);
    /** Return tasks in one list. */
    List<Task> findByList(String listId);
    /** Return all tasks in all lists owned by ownerId. */
    List<Task> findAllByOwner(String ownerId);
    /** Delete an existing task. */
    void delete(String taskId);
}
