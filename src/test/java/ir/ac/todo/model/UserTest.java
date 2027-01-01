
package ir.ac.todo.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void shouldCreateUserWithValidData() {
        User user = new User("john", "hashed-password");

        assertNotNull(user.getId());
        assertEquals("john", user.getUsername());
        assertEquals("hashed-password", user.getPasswordHash());
    }

    @Test
    void shouldRejectBlankUsername() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new User(" ", "hashed-password")
        );
    }

    @Test
    void shouldRejectBlankPasswordHash() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new User("john", " ")
        );
    }
}
