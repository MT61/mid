
package ir.ac.todo.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TodoListTest {

    @Test
    void shouldCreateTodoListWithValidData() {
        User user = new User("john", "hash");
        TodoList list = new TodoList("University", user.getId());

        assertNotNull(list.getId());
        assertEquals(user.getId(), list.getOwnerId());
        assertEquals("University", list.getName());
        assertNotNull(list.getCreatedAt());
    }

    @Test
    void shouldRenameTodoList() {
        User user = new User("john", "hash");
        TodoList list = new TodoList("Old name", user.getId());

        list.rename("New name");

        assertEquals("New name", list.getName());
    }

    @Test
    void shouldRejectBlankName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TodoList(" ", "owner-123")
        );
    }

    @Test
    void shouldRejectBlankOwnerId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TodoList("University", " ")
        );
    }
}
