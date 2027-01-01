package ir.ac.todo.service;
import ir.ac.todo.repository.memory.InMemoryUserRepository;
import ir.ac.todo.security.PasswordHasher;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class AuthServiceTest {
 @Test void registrationAndLoginWorkAndPasswordsAreHashed(){
   var repo=new InMemoryUserRepository();var service=new AuthService(repo,new PasswordHasher());
   var user=service.register(" alice ","long-password");
   assertNotEquals("long-password",user.getPasswordHash());
   assertTrue(service.login("alice","long-password").isPresent());
   assertTrue(service.login("alice","wrong-password").isEmpty());
   assertThrows(IllegalArgumentException.class,()->service.register("ALICE","another-password"));
 }
}
