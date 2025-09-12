package com.example.todoappcbl.repository;

import android.content.Context;

import com.example.todoappcbl.model.Todo;
import com.example.todoappcbl.util.SharedPreferencesHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/*

TodoRepository manages CRUD operations, filtering, and sorting of tasks

* CRUD operations for todos.
Filtering (completed, active, by tag, by date).
Sorting by due date.
Works per user (tasks linked to username).
* */

/**
 * Repository class to handle todo operations
 */
public class TodoRepository {
    private final SharedPreferencesHelper preferencesHelper;
    private final UserRepository userRepository;
    
    public TodoRepository(Context context) {
        preferencesHelper = new SharedPreferencesHelper(context);
        userRepository = new UserRepository(context);
    }
    
    /**
     * Add a new todo item
     * @param todo Todo item to add
     * @return true if added successfully, false otherwise
     */
    public boolean addTodo(Todo todo) {
        List<Todo> todos = getTodos();
        todos.add(todo);
        return preferencesHelper.saveTodos(todos);
    }
    
    /**
     * Update an existing todo item
     * @param todo Todo item to update
     * @return true if updated successfully, false otherwise
     */
    public boolean updateTodo(Todo todo) {
        List<Todo> todos = getTodos();
        for (int i = 0; i < todos.size(); i++) {
            if (todos.get(i).getId().equals(todo.getId())) {
                todos.set(i, todo);
                return preferencesHelper.saveTodos(todos);
            }
        }
        return false;
    }
    
    /**
     * Delete a todo item
     * @param todoId ID of the todo item to delete
     * @return true if deleted successfully, false otherwise
     */
    public boolean deleteTodo(String todoId) {
        List<Todo> todos = getTodos();
        for (int i = 0; i < todos.size(); i++) {
            if (todos.get(i).getId().equals(todoId)) {
                todos.remove(i);
                return preferencesHelper.saveTodos(todos);
            }
        }
        return false;
    }
    
    /**
     * Get all todo items for the current user
     * @return List of todo items
     */
    public List<Todo> getTodos() {
        String currentUsername = getCurrentUsername();
        if (currentUsername == null) {
            return new ArrayList<>();
        }
        
        List<Todo> allTodos = preferencesHelper.getTodos();
        return allTodos.stream()
                .filter(todo -> todo.getUsername().equals(currentUsername))
                .collect(Collectors.toList());
    }
    
    /**
     * Get a todo item by ID
     * @param todoId ID of the todo item
     * @return Todo item or null if not found
     */
    public Todo getTodoById(String todoId) {
        List<Todo> todos = getTodos();
        for (Todo todo : todos) {
            if (todo.getId().equals(todoId)) {
                return todo;
            }
        }
        return null;
    }
    
    /**
     * Mark a todo item as completed
     * @param todoId ID of the todo item
     * @return true if marked successfully, false otherwise
     */
    public boolean markTodoAsCompleted(String todoId) {
        Todo todo = getTodoById(todoId);
        if (todo != null) {
            todo.setCompleted(true);
            return updateTodo(todo);
        }
        return false;
    }
    
    /**
     * Get todo items sorted by due date
     * @param ascending true for ascending order, false for descending
     * @return Sorted list of todo items
     */
    public List<Todo> getTodosSortedByDueDate(boolean ascending) {
        List<Todo> todos = getTodos();
        Collections.sort(todos, new Comparator<Todo>() {
            @Override
            public int compare(Todo t1, Todo t2) {
                // Handle null due dates
                if (t1.getDueDate() == null && t2.getDueDate() == null) {
                    return 0;
                } else if (t1.getDueDate() == null) {
                    return ascending ? 1 : -1;
                } else if (t2.getDueDate() == null) {
                    return ascending ? -1 : 1;
                }
                
                // Compare due dates
                int result = t1.getDueDate().compareTo(t2.getDueDate());
                return ascending ? result : -result;
            }
        });
        return todos;
    }
    
    /**
     * Get todo items with a specific tag
     * @param tag Tag to filter by
     * @return Filtered list of todo items
     */
    public List<Todo> getTodosByTag(String tag) {
        List<Todo> todos = getTodos();
        List<Todo> filteredTodos = new ArrayList<>();
        
        for (Todo todo : todos) {
            if (todo.getTags() != null && todo.getTags().contains(tag)) {
                filteredTodos.add(todo);
            }
        }
        
        return filteredTodos;
    }
    
    /**
     * Get todo items due before a specific date
     * @param date Date to filter by
     * @return Filtered list of todo items
     */
    public List<Todo> getTodosDueBefore(Date date) {
        List<Todo> todos = getTodos();
        List<Todo> filteredTodos = new ArrayList<>();
        
        for (Todo todo : todos) {
            if (todo.getDueDate() != null && todo.getDueDate().before(date)) {
                filteredTodos.add(todo);
            }
        }
        
        return filteredTodos;
    }
    
    /**
     * Get completed todo items
     * @return List of completed todo items
     */
    public List<Todo> getCompletedTodos() {
        List<Todo> todos = getTodos();
        List<Todo> completedTodos = new ArrayList<>();
        
        for (Todo todo : todos) {
            if (todo.isCompleted()) {
                completedTodos.add(todo);
            }
        }
        
        return completedTodos;
    }
    
    /**
     * Get incomplete todo items
     * @return List of incomplete todo items
     */
    public List<Todo> getIncompleteTodos() {
        List<Todo> todos = getTodos();
        List<Todo> incompleteTodos = new ArrayList<>();
        
        for (Todo todo : todos) {
            if (!todo.isCompleted()) {
                incompleteTodos.add(todo);
            }
        }
        
        return incompleteTodos;
    }
    
    /**
     * Get the username of the current user
     * @return Username or null if no user is logged in
     */
    private String getCurrentUsername() {
        if (userRepository.getCurrentUser() != null) {
            return userRepository.getCurrentUser().getUsername();
        }
        return null;
    }
    
    /**
     * Get todos by username
     * @param username Username to filter by
     * @return List of todos for the specified user
     */
    public List<Todo> getTodosByUsername(String username) {
        List<Todo> allTodos = preferencesHelper.getTodos();
        List<Todo> userTodos = new ArrayList<>();
        
        for (Todo todo : allTodos) {
            if (todo.getUsername().equals(username)) {
                userTodos.add(todo);
            }
        }
        
        return userTodos;
    }
    
    /**
     * Get todos by username sorted by due date (ascending)
     * @param username Username to filter by
     * @return List of todos sorted by due date
     */
    public List<Todo> getTodosByUsernameOrderByDueDate(String username) {
        List<Todo> userTodos = getTodosByUsername(username);
        
        // Sort by due date (null dates at the end)
        Collections.sort(userTodos, (todo1, todo2) -> {
            if (todo1.getDueDate() == null && todo2.getDueDate() == null) {
                return 0;
            } else if (todo1.getDueDate() == null) {
                return 1;
            } else if (todo2.getDueDate() == null) {
                return -1;
            }
            return todo1.getDueDate().compareTo(todo2.getDueDate());
        });
        
        return userTodos;
    }
    
    /**
     * Get todos by username filtered by completion status
     * @param username Username to filter by
     * @param isCompleted Filter for completed status
     * @return Filtered list of todos
     */
    public List<Todo> getTodosByUsernameAndCompletionStatus(String username, boolean isCompleted) {
        List<Todo> userTodos = getTodosByUsername(username);
        List<Todo> filteredTodos = new ArrayList<>();
        
        for (Todo todo : userTodos) {
            if (todo.isCompleted() == isCompleted) {
                filteredTodos.add(todo);
            }
        }
        
        return filteredTodos;
    }
    
    /**
     * Get todos by username filtered by tag
     * @param username Username to filter by
     * @param tag Tag to filter by
     * @return Filtered list of todos
     */
    public List<Todo> getTodosByUsernameAndTag(String username, String tag) {
        List<Todo> userTodos = getTodosByUsername(username);
        List<Todo> filteredTodos = new ArrayList<>();
        
        for (Todo todo : userTodos) {
            if (todo.getTags() != null && todo.getTags().contains(tag)) {
                filteredTodos.add(todo);
            }
        }
        
        return filteredTodos;
    }
}