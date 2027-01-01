package ir.ac.todo.repository.memory;
import ir.ac.todo.model.Task;
import ir.ac.todo.repository.TaskRepository;
import ir.ac.todo.repository.ListRepository;
import java.util.*;
import java.util.stream.Collectors;
public class InMemoryTaskRepository implements TaskRepository {
    private final Map<String,Task> tasks=new LinkedHashMap<>();
    private final ListRepository lists;
    public InMemoryTaskRepository(ListRepository lists){this.lists=Objects.requireNonNull(lists);}
    public void save(Task task){tasks.put(task.getId(),task);}
    public Optional<Task> findOwned(String id,String ownerId){
        Task t=tasks.get(id);
        return t!=null && lists.findById(t.getListId(),ownerId).isPresent()?Optional.of(t):Optional.empty();
    }
    public List<Task> findByList(String listId){return tasks.values().stream().filter(t->t.getListId().equals(listId)).collect(Collectors.toList());}
    public List<Task> findAllByOwner(String ownerId){
        return tasks.values().stream().filter(t->lists.findById(t.getListId(),ownerId).isPresent()).collect(Collectors.toList());
    }
    public void delete(String id){tasks.remove(id);}
}
