
package ir.ac.todo.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    @Test
    void shouldCreateTaskWithDefaultValues() {
        Task task = new Task(
                "Study Java",
                null,
                null,
                null,
                "list-123"
        );

        assertNotNull(task.getId());
        assertEquals(Priority.MEDIUM, task.getPriority());
        assertEquals(TaskStatus.PENDING, task.getStatus());
        assertEquals("", task.getDescription());
    }

    @Test
    void shouldUpdateTaskDetails() {
        Task task = new Task(
                "Old title",
                null,
                null,
                null,
                "list-123"
        );

        task.update(
                "New title",
                "Description",
                LocalDate.now().plusDays(2),
                Priority.HIGH
        );

        assertEquals("New title", task.getTitle());
        assertEquals("Description", task.getDescription());
        assertEquals(Priority.HIGH, task.getPriority());
    }

    @Test
    void completedTaskShouldNotBeOverdue() {
        Task task = new Task(
                "Task",
                null,
                LocalDate.now().minusDays(1),
                null,
                "list-123"
        );

        task.setStatus(TaskStatus.COMPLETED);

        assertFalse(task.isOverdue());
    }

    @Test
    void pendingTaskWithPastDueDateShouldBeOverdue() {
        Task task = new Task(
                "Task",
                null,
                LocalDate.now().minusDays(1),
                null,
                "list-123"
        );

        assertTrue(task.isOverdue());
    }
}
