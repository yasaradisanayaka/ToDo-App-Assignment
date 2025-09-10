package com.example.todoappcbl.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.todoappcbl.MainActivity;
import com.example.todoappcbl.R;
import com.example.todoappcbl.model.User;
import com.example.todoappcbl.repository.UserRepository;
import com.example.todoappcbl.util.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/*
* Screen where new users can create accounts.
Validates:
Username not empty & not already taken.
Email format valid.
Password not empty.
Confirm password matches.
If registration successful → goes to MainActivity.
If username already exists → shows error.
Role: Handles user registration.
* */

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilUsername, tilEmail, tilPassword, tilConfirmPassword;
    private TextInputEditText etUsername, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvLogin;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize UserRepository
        userRepository = new UserRepository(this);

        // Initialize views
        initViews();

        // Set click listeners
        setupClickListeners();
    }

    private void initViews() {
        tilUsername = findViewById(R.id.til_username);
        tilEmail = findViewById(R.id.til_email);
        tilPassword = findViewById(R.id.til_password);
        tilConfirmPassword = findViewById(R.id.til_confirm_password);
        
        etUsername = findViewById(R.id.et_username);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        
        btnRegister = findViewById(R.id.btn_register);
        tvLogin = findViewById(R.id.tv_login);
    }

    private void setupClickListeners() {
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptRegistration();
            }
        });

        tvLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToLogin();
            }
        });
    }

    private void attemptRegistration() {
        // Reset errors
        tilUsername.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);

        // Get values
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // Validate inputs
        boolean cancel = false;
        View focusView = null;

        // Validate using ValidationUtils

        // Check for a valid confirm password
        String confirmPasswordError = ValidationUtils.validatePasswordsMatch(this, password, confirmPassword);
        if (confirmPasswordError != null) {
            tilConfirmPassword.setError(confirmPasswordError);
            focusView = etConfirmPassword;
            cancel = true;
        }

        // Check for a valid password
        String passwordError = ValidationUtils.validatePassword(this, password);
        if (passwordError != null) {
            tilPassword.setError(passwordError);
            focusView = etPassword;
            cancel = true;
        }

        // Check for a valid email
        String emailError = ValidationUtils.validateEmail(this, email);
        if (emailError != null) {
            tilEmail.setError(emailError);
            focusView = etEmail;
            cancel = true;
        }

        // Check for a valid username
        String usernameError = ValidationUtils.validateUsername(this, username, true, userRepository);
        if (usernameError != null) {
            tilUsername.setError(usernameError);
            focusView = etUsername;
            cancel = true;
        }

        if (cancel) {
            // There was an error; don't attempt registration and focus the first
            // form field with an error.
            focusView.requestFocus();
        } else {
            // Perform the registration attempt
            performRegistration(username, email, password);
        }
    }

    private boolean isEmailValid(String email) {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private void performRegistration(String username, String email, String password) {
        User newUser = new User(username, password, email);
        boolean success = userRepository.register(newUser);

        if (success) {
            Toast.makeText(this, R.string.success_registration, Toast.LENGTH_SHORT).show();
            navigateToMainActivity();
            finish();
        } else {
            // This should not happen as we've already validated the username
            Toast.makeText(this, R.string.error_username_exists, Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateToMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
    }

    private void navigateToLogin() {
        finish(); // This will go back to the login activity if it's in the back stack
    }
}