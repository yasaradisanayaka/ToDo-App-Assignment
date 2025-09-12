package com.example.todoappcbl;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.todoappcbl.auth.LoginActivity;
import com.example.todoappcbl.repository.UserRepository;

/*

Activities handle the UI and navigation—for example,
SplashActivity shows the splash screen and checks if the user is logged in

* Shows splash screen for 1 seconds.
Checks if a user is already logged in using UserRepository.
If logged in → opens MainActivity.
If not logged in → opens LoginActivity.
Role: Entry point of the app, decides where to navigate.
* */

public class SplashActivity extends AppCompatActivity {

    // Splash screen display time in milliseconds
    private static final int SPLASH_DISPLAY_TIME = 1000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Use Handler to delay the start of the next activity
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Check if user is logged in
            UserRepository userRepository = new UserRepository(SplashActivity.this);
            Intent intent;
            
            if (userRepository.isUserLoggedIn()) {
                // User is logged in, go to MainActivity
                intent = new Intent(SplashActivity.this, MainActivity.class);
            } else {
                // User is not logged in, go to LoginActivity
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            
            startActivity(intent);
            
            // Close the splash activity
            finish();
        }, SPLASH_DISPLAY_TIME);
    }
}