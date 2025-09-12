package com.example.todoappcbl.repository;

import android.content.Context;

import com.example.todoappcbl.model.User;
import com.example.todoappcbl.util.SharedPreferencesHelper;

import java.util.List;

/*

Data layer: UserRepository manages user registration, login, and logout

* Handles user registration, login, logout.
Checks if username is taken.
Stores current logged-in user.
* */

/**
 * Repository class to handle user authentication operations
 */
public class UserRepository {
    private final SharedPreferencesHelper preferencesHelper;
    
    public UserRepository(Context context) {
        preferencesHelper = new SharedPreferencesHelper(context);
    }
    
    /**
     * Register a new user
     * @param username Username for the new user
     * @param password Password for the new user
     * @param email Email for the new user
     * @return true if registration successful, false if username already exists
     */
    public boolean registerUser(String username, String password, String email) {
        User newUser = new User(username, password, email);
        return preferencesHelper.addUser(newUser);
    }
    
    /**
     * Register a new user
     * @param user User object to register
     * @return true if registration successful, false if username already exists
     */
    public boolean register(User user) {
        return preferencesHelper.addUser(user);
    }
    
    /**
     * Login a user with username and password
     * @param username Username to login with
     * @param password Password to login with
     * @return true if login successful, false otherwise
     */
    public boolean loginUser(String username, String password) {
        User user = preferencesHelper.validateUser(username, password);
        if (user != null) {
            preferencesHelper.saveCurrentUser(user);
            return true;
        }
        return false;
    }
    
    /**
     * Get the currently logged in user
     * @return Current user or null if no user is logged in
     */
    public User getCurrentUser() {
        return preferencesHelper.getCurrentUser();
    }
    
    /**
     * Check if a user is currently logged in
     * @return true if a user is logged in, false otherwise
     */
    public boolean isUserLoggedIn() {
        return preferencesHelper.getCurrentUser() != null;
    }
    
    /**
     * Logout the current user
     */
    public void logoutUser() {
        preferencesHelper.clearCurrentUser();
    }
    
    /**
     * Check if a username is already taken
     * @param username Username to check
     * @return true if username is taken, false otherwise
     */
    public boolean isUsernameTaken(String username) {
        List<User> users = preferencesHelper.getUsers();
        
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return true; // Username is taken
            }
        }
        
        return false; // Username is available
    }
}