package ir.ac.todo.service;
import ir.ac.todo.model.User;
import ir.ac.todo.repository.UserRepository;
import ir.ac.todo.security.PasswordHasher;
import java.util.Optional;
public class AuthService {
    private final UserRepository users; private final PasswordHasher hasher;
    public AuthService(UserRepository users,PasswordHasher hasher){this.users=users;this.hasher=hasher;}
    public User register(String username,String password){
        if(username==null || username.trim().isEmpty()) throw new IllegalArgumentException("Username is required");
        if(password==null || password.length()<8) throw new IllegalArgumentException("Password must be at least 8 characters");
        String normalized=username.trim();
        if(users.findByUsername(normalized).isPresent()) throw new IllegalArgumentException("Username already exists");
        User u=new User(normalized,hasher.hash(password)); users.save(u); return u;
    }
    public Optional<User> login(String username,String password){
        if(username==null || password==null) return Optional.empty();
        return users.findByUsername(username.trim()).filter(u->hasher.verify(password,u.getPasswordHash()));
    }
}
