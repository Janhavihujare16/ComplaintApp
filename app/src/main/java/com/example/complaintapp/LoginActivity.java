package com.example.complaintapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    EditText editTextEmail, editTextPassword;
    Button loginBtn;
    TextView signupBtn;

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // 🔹 Initialize views
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        loginBtn = findViewById(R.id.loginBtn);
        signupBtn = findViewById(R.id.signupBtn);

        // 🔹 Firebase Auth
        auth = FirebaseAuth.getInstance();

        // ============================
        // 🔐 LOGIN BUTTON
        // ============================
        loginBtn.setOnClickListener(v -> {

            String email = editTextEmail.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Enter all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {

                        if (task.isSuccessful()) {

                            Toast.makeText(LoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();

                            // 🔥 ADMIN CHECK
                            if (email.equals("admin@gmail.com")) {

                                startActivity(new Intent(LoginActivity.this, AdminActivity.class));

                            } else {

                                startActivity(new Intent(LoginActivity.this, CategoryActivity.class));
                            }

                            finish();

                        } else {
                            Toast.makeText(LoginActivity.this, "Login Failed", Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        // ============================
        // 📝 SIGNUP BUTTON
        // ============================
        signupBtn.setOnClickListener(v -> {

            String email = editTextEmail.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Enter all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {

                        if (task.isSuccessful()) {

                            Toast.makeText(LoginActivity.this, "Signup Successful", Toast.LENGTH_SHORT).show();

                            // After signup go to student flow
                            startActivity(new Intent(LoginActivity.this, CategoryActivity.class));
                            finish();

                        } else {
                            Toast.makeText(LoginActivity.this, "Signup Failed", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
}