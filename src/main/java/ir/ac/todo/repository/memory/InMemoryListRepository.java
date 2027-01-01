package ir.ac.todo.repository.memory;
import ir.ac.todo.model.TodoList;
import ir.ac.todo.repository.*;
import java.util.*;
import java.util.stream.Collectors;
public class InMemoryListRepository implements ListRepository {
    private final Map<String,TodoList> lists=new LinkedHashMap<>();
    public void save(TodoList list){
        if(existsByName(list.getOwnerId(),list.getName())) throw new RepositoryException("List name already exists");
        lists.put(list.getId(),list);
    }
    public Optional<TodoList> findById(String id,String ownerId){
        TodoList l=lists.get(id); return l!=null && l.getOwnerId().equals(ownerId)?Optional.of(l):Optional.empty();
    }
    public List<TodoList> findAllByOwner(String ownerId){
        return lists.values().stream().filter(l->l.getOwnerId().equals(ownerId)).collect(Collectors.toList());
    }
    public void delete(String id){lists.remove(id);}
    public boolean existsByName(String ownerId,String name){
        return lists.values().stream().anyMatch(l->l.getOwnerId().equals(ownerId)&&l.getName().equalsIgnoreCase(name.trim()));
    }
}
