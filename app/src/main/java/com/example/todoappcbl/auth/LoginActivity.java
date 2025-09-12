package com.example.todoappcbl.auth;

import android.content.Intent;
import android.os.Bundle;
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

LoginActivity and RegisterActivity handle authentication

* Screen where existing users can log in.
Uses:
ValidationUtils → validate inputs.
UserRepository → check credentials and login.
If login is successful → goes to MainActivity.
If not → shows error.
Has a link to go to RegisterActivity.
Role: Handles authentication (login).
* */

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilUsername, tilPassword;
    private TextInputEditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize UserRepository
        userRepository = new UserRepository(this);

        // Check if user is already logged in
        if (userRepository.isUserLoggedIn()) {
            navigateToMainActivity();
            finish();
            return;
        }

        // Initialize views
        initViews();

        // Set click listeners
        setupClickListeners();
    }

    private void initViews() {
        tilUsername = findViewById(R.id.til_username);
        tilPassword = findViewById(R.id.til_password);
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvRegister = findViewById(R.id.tv_register);
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });

        tvRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToRegister();
            }
        });
    }

    private void attemptLogin() {
        // Reset errors
        tilUsername.setError(null);
        tilPassword.setError(null);

        // Get values
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validate inputs
        boolean cancel = false;
        View focusView = null;

        // Check for a valid password
        String passwordError = ValidationUtils.validatePassword(this, password);
        if (passwordError != null) {
            tilPassword.setError(passwordError);
            focusView = etPassword;
            cancel = true;
        }

        // Check for a valid username
        String usernameError = ValidationUtils.validateUsername(this, username, false, null);
        if (usernameError != null) {
            tilUsername.setError(usernameError);
            focusView = etUsername;
            cancel = true;
        }

        if (cancel) {
            // There was an error; don't attempt login and focus the first
            // form field with an error.
            focusView.requestFocus();
        } else {
            // Perform the login attempt
            performLogin(username, password);
        }
    }

    private void performLogin(String username, String password) {
        boolean success = userRepository.loginUser(username, password);

        if (success) {
            navigateToMainActivity();
            finish();
        } else {
            Toast.makeText(this, R.string.error_invalid_credentials, Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateToMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
    }

    private void navigateToRegister() {
        Intent intent = new Intent(this, RegisterActivity.class);
        startActivity(intent);
    }
}