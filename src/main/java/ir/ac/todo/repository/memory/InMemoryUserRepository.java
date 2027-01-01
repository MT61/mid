package ir.ac.todo.repository.memory;
import ir.ac.todo.model.User;
import ir.ac.todo.repository.*;
import java.util.*;
public class InMemoryUserRepository implements UserRepository {
    private final Map<String,User> users=new HashMap<>();
    public Optional<User> findByUsername(String username){return Optional.ofNullable(users.get(username.trim().toLowerCase(Locale.ROOT)));}
    public void save(User user){
        String key=user.getUsername().trim().toLowerCase(Locale.ROOT);
        if(users.containsKey(key)) throw new RepositoryException("Username already exists");
        users.put(key,user);
    }
}
