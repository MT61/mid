package ir.ac.todo.repository;
import ir.ac.todo.model.User;
import java.util.Optional;
public interface UserRepository {
    /** Find user by normalized username. Empty means no such user; storage failures throw RepositoryException. */
    Optional<User> findByUsername(String username);
    /** Save a new user. Duplicate normalized usernames are rejected with RepositoryException. */
    void save(User user);
}
