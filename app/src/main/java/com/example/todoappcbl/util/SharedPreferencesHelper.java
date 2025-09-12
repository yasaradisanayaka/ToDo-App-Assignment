package com.example.todoappcbl.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import com.example.todoappcbl.model.Todo;
import com.example.todoappcbl.model.User;

/*
SharedPreferencesHelper class that uses Gson to convert objects to JSON and persist them locally
The app includes an authentication system where users can register and log in, which I implemented using SharedPreferences.
Once logged in, each user can create, edit, and delete tasks. A task includes a title, description, due date, priority, and tags.
Users can also mark tasks as completed or active, and filter or sort them—
for example, by status or due date.

* Stores users, current user, todos using SharedPreferences.
Uses Gson to serialize objects (convert to JSON).
* */

/**
 * Helper class to manage SharedPreferences operations for user data
 */
public class SharedPreferencesHelper {
    private static final String PREF_NAME = "TodoAppPrefs";
    private static final String KEY_USERS = "users";
    private static final String KEY_CURRENT_USER = "current_user";
    private static final String KEY_TODOS = "todos";
    
    private final SharedPreferences sharedPreferences;
    private final Gson gson;
    
    public SharedPreferencesHelper(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }
    
    /**
     * Save a list of users to SharedPreferences
     * @param users List of users to save
     */
    public void saveUsers(List<User> users) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        String json = gson.toJson(users);
        editor.putString(KEY_USERS, json);
        editor.apply();
    }
    
    /**
     * Get the list of users from SharedPreferences
     * @return List of users or empty list if none found
     */
    public List<User> getUsers() {
        String json = sharedPreferences.getString(KEY_USERS, null);
        if (json == null) {
            return new ArrayList<>();
        } else {
            Type type = new TypeToken<List<User>>() {}.getType();
            return gson.fromJson(json, type);
        }
    }
    
    /**
     * Save the current logged in user
     * @param user User to save as current user
     */
    public void saveCurrentUser(User user) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        String json = gson.toJson(user);
        editor.putString(KEY_CURRENT_USER, json);
        editor.apply();
    }
    
    /**
     * Get the current logged in user
     * @return Current user or null if no user is logged in
     */
    public User getCurrentUser() {
        String json = sharedPreferences.getString(KEY_CURRENT_USER, null);
        if (json == null) {
            return null;
        } else {
            return gson.fromJson(json, User.class);
        }
    }
    
    /**
     * Clear the current user (logout)
     */
    public void clearCurrentUser() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(KEY_CURRENT_USER);
        editor.apply();
    }
    
    /**
     * Save a list of todos to SharedPreferences
     * @param todos List of todos to save
     * @return true if saved successfully
     */
    public boolean saveTodos(List<Todo> todos) {
        try {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            String json = gson.toJson(todos);
            editor.putString(KEY_TODOS, json);
            editor.apply();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get the list of todos from SharedPreferences
     * @return List of todos or empty list if none found
     */
    public List<Todo> getTodos() {
        String json = sharedPreferences.getString(KEY_TODOS, null);
        if (json == null) {
            return new ArrayList<>();
        } else {
            Type type = new TypeToken<List<Todo>>(){}.getType();
            List<Todo> todos = gson.fromJson(json, type);
            return todos != null ? todos : new ArrayList<>();
        }
    }
    
    /**
     * Add a new user to the list of users
     * @param user User to add
     * @return true if user was added, false if username already exists
     */
    public boolean addUser(User user) {
        List<User> users = getUsers();
        
        // Check if username already exists
        for (User existingUser : users) {
            if (existingUser.getUsername().equals(user.getUsername())) {
                return false; // Username already exists
            }
        }
        
        // Add new user
        users.add(user);
        saveUsers(users);
        return true;
    }
    
    /**
     * Check if a user with the given username and password exists
     * @param username Username to check
     * @param password Password to check
     * @return User object if credentials are valid, null otherwise
     */
    public User validateUser(String username, String password) {
        List<User> users = getUsers();
        
        for (User user : users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                return user; // Valid credentials
            }
        }
        
        return null; // Invalid credentials
    }
}