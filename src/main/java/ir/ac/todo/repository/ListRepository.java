package ir.ac.todo.repository;
import ir.ac.todo.model.TodoList;
import java.util.List;
import java.util.Optional;
public interface ListRepository {
    /** Save a list; duplicate names for the same owner are rejected. */
    void save(TodoList list);
    /** Find only within owner scope. Empty means missing or not owned by this user. */
    Optional<TodoList> findById(String id, String ownerId);
    /** Return all lists owned by the user. */
    List<TodoList> findAllByOwner(String ownerId);
    /** Delete a list after service has verified it is empty. */
    void delete(String id);
    /** Check name uniqueness for this owner, case-insensitively. */
    boolean existsByName(String ownerId, String normalizedName);
}
