package com.example.todoappcbl.util;

import android.content.Context;
import android.util.Patterns;

import com.example.todoappcbl.R;
import com.example.todoappcbl.repository.UserRepository;

/*
ValidationUtils class to handle input validation,
like checking email format and password matching
* Validates username, email, password, confirm password.
* */

/**
 * Utility class for validating user inputs in authentication forms
 */
public class ValidationUtils {

    /**
     * Validates a username
     * @param context Context for accessing resources
     * @param username Username to validate
     * @param checkExists Whether to check if username already exists
     * @param userRepository Repository to check username existence
     * @return Error message or null if valid
     */
    public static String validateUsername(Context context, String username, boolean checkExists, UserRepository userRepository) {
        if (username == null || username.trim().isEmpty()) {
            return context.getString(R.string.error_empty_username);
        }
        
        // Check if username already exists (for registration)
        if (checkExists && userRepository != null && userRepository.isUsernameTaken(username)) {
            return context.getString(R.string.error_username_exists);
        }
        
        return null; // Valid username
    }

    /**
     * Validates an email address
     * @param context Context for accessing resources
     * @param email Email to validate
     * @return Error message or null if valid
     */
    public static String validateEmail(Context context, String email) {
        if (email == null || email.trim().isEmpty()) {
            return context.getString(R.string.error_empty_email);
        }
        
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return context.getString(R.string.error_invalid_email);
        }
        
        return null; // Valid email
    }

    /**
     * Validates a password
     * @param context Context for accessing resources
     * @param password Password to validate
     * @return Error message or null if valid
     */
    public static String validatePassword(Context context, String password) {
        if (password == null || password.trim().isEmpty()) {
            return context.getString(R.string.error_empty_password);
        }
        
        return null; // Valid password
    }

    /**
     * Validates that passwords match
     * @param context Context for accessing resources
     * @param password Password to validate
     * @param confirmPassword Confirmation password to validate
     * @return Error message or null if valid
     */
    public static String validatePasswordsMatch(Context context, String password, String confirmPassword) {
        if (confirmPassword == null || confirmPassword.trim().isEmpty()) {
            return context.getString(R.string.error_empty_password);
        }
        
        if (!password.equals(confirmPassword)) {
            return context.getString(R.string.error_password_mismatch);
        }
        
        return null; // Valid password match
    }
}