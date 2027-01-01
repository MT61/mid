package ir.ac.todo.cli;
import ir.ac.todo.model.*;
import ir.ac.todo.service.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
public class ConsoleApp {
    private final AuthService auth; private final TodoService todo; private final Scanner in=new Scanner(System.in);
    private User current;
    public ConsoleApp(AuthService auth,TodoService todo){this.auth=auth;this.todo=todo;}
    public void run(){
        System.out.println("\n=== DAILY TODO MANAGER ===");
        while(true){
            if(current==null) guestMenu(); else userMenu();
        }
    }
    private void guestMenu(){
        System.out.println("\n1) Register  2) Login  0) Exit");
        switch(read("Choose: ")){case "1"->register();case "2"->login();case "0"->System.exit(0);default->System.out.println("Invalid choice.");}
    }
    private void register(){
        try {String u=read("Username: ");String pw=read("Password (min 8 chars): ");current=auth.register(u,pw);System.out.println("Account created. Welcome, "+current.getUsername()+"!");}
        catch(RuntimeException e){error(e);}
    }
    private void login(){
        String u=read("Username: ");String pw=read("Password: ");
        var result=auth.login(u,pw);
        if(result.isPresent()){current=result.get();System.out.println("Login successful.");}else System.out.println("Invalid username or password. You remain a guest.");
    }
    private void userMenu(){
        System.out.println("\n=== "+current.getUsername()+" ===");
        System.out.println("1) Create list  2) Show lists  3) Delete empty list  4) Add task");
        System.out.println("5) Show list tasks  6) Edit task  7) Toggle task status  8) Delete task");
        System.out.println("9) Show overdue tasks  10) Logout  0) Exit");
        switch(read("Choose: ")){
            case "1"->createList(); case "2"->showLists(); case "3"->deleteList(); case "4"->addTask();
            case "5"->showTasks(); case "6"->editTask(); case "7"->toggleTask(); case "8"->deleteTask();
            case "9"->showOverdue(); case "10"->{current=null;System.out.println("Logged out.");}
            case "0"->System.exit(0); default->System.out.println("Invalid choice.");
        }
    }
    private void createList(){try{todo.createList(current.getId(),read("List name: "));System.out.println("List created.");}catch(RuntimeException e){error(e);}}
    private void showLists(){
        var items=todo.getLists(current.getId());
        if(items.isEmpty()){System.out.println("You have no lists.");return;}
        items.forEach(x->System.out.printf("ID: %s | %s | Remaining: %d%n",x.list().getId(),x.list().getName(),x.pendingCount()));
    }
    private void deleteList(){
        try{String id=read("List ID: ");todo.deleteList(current.getId(),id);System.out.println("List deleted.");}catch(RuntimeException e){error(e);}
    }
    private void addTask(){
        try{String id=read("List ID: ");String title=read("Title: ");Priority pr=priority();
            LocalDate due=dateOptional();todo.addTask(current.getId(),id,title,pr,due);System.out.println("Task added.");
        }catch(RuntimeException e){error(e);}
    }
    private void showTasks(){
        try{var items=todo.getTasks(current.getId(),read("List ID: "));
            if(items.isEmpty()){System.out.println("This list is empty.");return;}
            items.forEach(this::printTask);
        }catch(RuntimeException e){error(e);}
    }
    private void editTask(){
        try{String id=read("Task ID: ");String title=read("New title: ");Priority pr=priority();LocalDate due=dateOptional();
            todo.updateTask(current.getId(),id,title,pr,due);System.out.println("Task updated.");
        }catch(RuntimeException e){error(e);}
    }
    private void toggleTask(){
        try{String id=read("Task ID: ");String s=read("New status (1 pending, 2 completed): ");
            TaskStatus next=s.equals("2")?TaskStatus.COMPLETED:TaskStatus.PENDING;
            if(!s.equals("1")&&!s.equals("2"))throw new IllegalArgumentException("Choose 1 or 2");
            todo.toggleTask(current.getId(),id,next);System.out.println("Status updated.");
        }catch(RuntimeException e){error(e);}
    }
    private void deleteTask(){
        try{String id=read("Task ID: ");if(read("Confirm deletion? (y/N): ").equalsIgnoreCase("y")){todo.deleteTask(current.getId(),id);System.out.println("Task deleted.");}else System.out.println("Cancelled; task remains.");}
        catch(RuntimeException e){error(e);}
    }
    private void showOverdue(){
        var items=todo.overdue(current.getId());
        if(items.isEmpty()){System.out.println("No overdue tasks.");return;}
        items.forEach(x->System.out.printf("%s | %s | List: %s | Due: %s%n",x.task().getId(),x.task().getTitle(),x.listName(),x.task().getDueDate()));
    }
    private Priority priority(){
        while(true){String s=read("Priority (1 low, 2 medium, 3 high): ");
            switch(s){case "1":return Priority.LOW;case "2":return Priority.MEDIUM;case "3":return Priority.HIGH;default:System.out.println("Invalid priority.");}}
    }
    private LocalDate dateOptional(){
        while(true){String s=read("Due date YYYY-MM-DD (blank = none): ");if(s.isBlank())return null;
            try{LocalDate d=LocalDate.parse(s);if(d.isBefore(LocalDate.now()))throw new DateTimeParseException("past",s,0);return d;}
            catch(DateTimeParseException e){System.out.println("Enter a valid date today or later.");}}
    }
    private void printTask(Task t){System.out.printf("ID: %s | %s | %s | %s | %s%n",t.getId(),t.getTitle(),t.getPriority(),t.getDueDate()==null?"No due date":t.getDueDate(),t.getStatus());}
    private String read(String prompt){System.out.print(prompt);if(!in.hasNextLine())System.exit(0);return in.nextLine().trim();}
    private void error(RuntimeException e){String msg=e instanceof NoSuchElementException?"Not found":e.getMessage();System.out.println("Error: "+msg);}
}
