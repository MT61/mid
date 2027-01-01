package ir.ac.todo.service;
import ir.ac.todo.model.*;
import ir.ac.todo.repository.memory.*;
import org.junit.jupiter.api.*;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
class TodoServiceTest {
    InMemoryListRepository lr; InMemoryTaskRepository tr; TodoService service; String owner="u1";
    @BeforeEach void setup(){lr=new InMemoryListRepository();tr=new InMemoryTaskRepository(lr);service=new TodoService(lr,tr);}
    @Test void listCountsOnlyPendingTasksAndBlocksDeleteUntilEmpty(){
        var l=service.createList(owner,"Work");
        var t=service.addTask(owner,l.getId(),"Write report",Priority.HIGH,null);
        assertEquals(1,service.getLists(owner).get(0).pendingCount());
        service.toggleTask(owner,t.getId(),TaskStatus.COMPLETED);
        assertEquals(0,service.getLists(owner).get(0).pendingCount());
        assertThrows(IllegalStateException.class,()->service.deleteList(owner,l.getId()));
        service.deleteTask(owner,t.getId()); service.deleteList(owner,l.getId());
        assertTrue(service.getLists(owner).isEmpty());
    }
    @Test void preventsCrossUserAccess(){
        var l=service.createList(owner,"Private");
        assertThrows(java.util.NoSuchElementException.class,()->service.getTasks("other",l.getId()));
    }
    @Test void editCompletedTaskIsRejected(){
        var l=service.createList(owner,"Work"); var t=service.addTask(owner,l.getId(),"A",Priority.LOW,null);
        service.toggleTask(owner,t.getId(),TaskStatus.COMPLETED);
        assertThrows(IllegalStateException.class,()->service.updateTask(owner,t.getId(),"B",Priority.HIGH,null));
        assertEquals("A",t.getTitle());
    }
    @Test void duplicateListNamesAreRejectedIgnoringCase(){
        service.createList(owner,"Work");
        assertThrows(IllegalArgumentException.class,()->service.createList(owner," work "));
    }

}
