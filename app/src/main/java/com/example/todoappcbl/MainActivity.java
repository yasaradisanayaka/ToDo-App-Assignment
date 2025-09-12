package com.example.todoappcbl;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todoappcbl.adapter.TodoAdapter;
import com.example.todoappcbl.auth.LoginActivity;
import com.example.todoappcbl.model.Todo;
import com.example.todoappcbl.repository.TodoRepository;
import com.example.todoappcbl.repository.UserRepository;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/*

MainActivity displays the list of todos

* Home screen after login.
•
Uses RecyclerView with TodoAdapter to display todos.
Features:
Add new todo (opens TodoDetailActivity).
Show todos for logged-in user only.
Filter todos (All, Completed, Active).
Sort by due date.
Logout option.
Edit/Delete todos with a popup menu.
Role: Central dashboard for managing tasks.
* */

public class MainActivity extends AppCompatActivity implements TodoAdapter.TodoItemListener {

    private RecyclerView todoRecyclerView;
    private TextView emptyView;
    private TodoAdapter todoAdapter;
    private TodoRepository todoRepository;
    private UserRepository userRepository;
    private FloatingActionButton addTodoFab;
    
    private final ActivityResultLauncher<Intent> todoDetailLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadTodos();
                }
            });
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        // Initialize repositories
        todoRepository = new TodoRepository(this);
        userRepository = new UserRepository(this);
        
        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        // Initialize views
        todoRecyclerView = findViewById(R.id.todo_list);
        emptyView = findViewById(R.id.empty_view);
        addTodoFab = findViewById(R.id.fab_add_todo);
        
        // Set up RecyclerView
        todoRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        todoAdapter = new TodoAdapter(this, this);
        todoRecyclerView.setAdapter(todoAdapter);
        
        // Set up FAB
        addTodoFab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, TodoDetailActivity.class);
            todoDetailLauncher.launch(intent);
        });
        
        // Check if we need to create sample todos for testing
        checkAndCreateSampleTodos();
        
        // Load todos
        loadTodos();
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        loadTodos();
    }
    
    private void loadTodos() {
        List<Todo> todos = todoRepository.getTodosByUsername(userRepository.getCurrentUser().getUsername());
        todoAdapter.setTodoList(todos);
        updateEmptyViewVisibility();
    }
    
    /**
     * Updates the visibility of the empty view based on the adapter's item count
     */
    private void updateEmptyViewVisibility() {
        // Show empty view if no todos
        if (todoAdapter.getItemCount() == 0) {
            emptyView.setVisibility(View.VISIBLE);
            todoRecyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            todoRecyclerView.setVisibility(View.VISIBLE);
        }
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        String username = userRepository.getCurrentUser().getUsername();
        
        if (id == R.id.action_logout) {
            logout();
            return true;
        } else if (id == R.id.filter_all) {
            loadTodos(); // Load all todos
            return true;
        } else if (id == R.id.filter_completed) {
            List<Todo> completedTodos = todoRepository.getTodosByUsernameAndCompletionStatus(username, true);
            todoAdapter.setTodoList(completedTodos);
            updateEmptyViewVisibility();
            return true;
        } else if (id == R.id.filter_active) {
            List<Todo> activeTodos = todoRepository.getTodosByUsernameAndCompletionStatus(username, false);
            todoAdapter.setTodoList(activeTodos);
            updateEmptyViewVisibility();
            return true;
        } else if (id == R.id.sort_date) {
            List<Todo> sortedTodos = todoRepository.getTodosByUsernameOrderByDueDate(username);
            todoAdapter.setTodoList(sortedTodos);
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    private void logout() {
        userRepository.logoutUser();
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    @Override
    public void onTodoClicked(Todo todo) {
        Intent intent = new Intent(MainActivity.this, TodoDetailActivity.class);
        intent.putExtra(TodoDetailActivity.EXTRA_TODO_ID, todo.getId());
        todoDetailLauncher.launch(intent);
    }
    
    @Override
    public void onTodoCompleted(Todo todo, boolean isCompleted) {
        todo.setCompleted(isCompleted);
        todoRepository.updateTodo(todo);
    }
    
    @Override
    public void onTodoOptionsClicked(View view, Todo todo) {
        PopupMenu popup = new PopupMenu(this, view);
        popup.inflate(R.menu.menu_todo_options);
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            
            if (id == R.id.action_edit) {
                Intent intent = new Intent(MainActivity.this, TodoDetailActivity.class);
                intent.putExtra(TodoDetailActivity.EXTRA_TODO_ID, todo.getId());
                todoDetailLauncher.launch(intent);
                return true;
            } else if (id == R.id.action_delete) {
                showDeleteConfirmationDialog(todo);
                return true;
            }
            
            return false;
        });
        popup.show();
    }
    
    private void showDeleteConfirmationDialog(Todo todo) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_todo)
                .setMessage(R.string.confirm_delete)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    todoRepository.deleteTodo(todo.getId());
                    todoAdapter.removeTodo(todo);
                    if (todoAdapter.getItemCount() == 0) {
                        emptyView.setVisibility(View.VISIBLE);
                        todoRecyclerView.setVisibility(View.GONE);
                    }
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }
    
    /**
     * Creates sample todos for testing if the user has no todos yet
     */
    private void checkAndCreateSampleTodos() {
        String username = userRepository.getCurrentUser().getUsername();
        List<Todo> userTodos = todoRepository.getTodosByUsername(username);
        
        // Only create sample todos if the user has none
        if (userTodos.isEmpty()) {
            // Create sample todos with different priorities, completion states, and due dates
            Calendar calendar = Calendar.getInstance();
            
            // Todo 1: High priority, due today
            Todo todo1 = new Todo();
            todo1.setTitle("Welcome to Todo App!");
            todo1.setDescription("This is a sample todo to help you get started. You can edit or delete it.");
            todo1.setUsername(username);
            todo1.setCompleted(false);
            todo1.setPriority("High");
            todo1.setDueDate(calendar.getTime());
            List<String> tags1 = new ArrayList<>();
            tags1.add("Sample");
            tags1.add("Welcome");
            todo1.setTags(tags1);
            todoRepository.addTodo(todo1);
            
            // Todo 2: Medium priority, due tomorrow
            calendar.add(Calendar.DAY_OF_MONTH, 1);
            Todo todo2 = new Todo();
            todo2.setTitle("Try adding a new todo");
            todo2.setDescription("Click the + button to add your own todo item");
            todo2.setUsername(username);
            todo2.setCompleted(false);
            todo2.setPriority("Medium");
            todo2.setDueDate(calendar.getTime());
            List<String> tags2 = new ArrayList<>();
            tags2.add("Tutorial");
            todo2.setTags(tags2);
            todoRepository.addTodo(todo2);
            
            // Todo 3: Low priority, completed, due yesterday
            calendar.add(Calendar.DAY_OF_MONTH, -2);
            Todo todo3 = new Todo();
            todo3.setTitle("Completed todo example");
            todo3.setDescription("This is what a completed todo looks like");
            todo3.setUsername(username);
            todo3.setCompleted(true);
            todo3.setPriority("Low");
            todo3.setDueDate(calendar.getTime());
            List<String> tags3 = new ArrayList<>();
            tags3.add("Example");
            tags3.add("Completed");
            todo3.setTags(tags3);
            todoRepository.addTodo(todo3);
        }
    }
}