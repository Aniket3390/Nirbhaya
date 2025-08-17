package com.example.nirbhaya;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class register extends AppCompatActivity {

    private EditText name, pass, email, password;
    private Button register;
    private TextView text;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.register);

        name = findViewById(R.id.Name);
        email = findViewById(R.id.email);
        password = findViewById(R.id.Pass);
        pass = findViewById(R.id.ConPassword);
        register = findViewById(R.id.btnregister);
        text = findViewById(R.id.tv);

        mAuth = FirebaseAuth.getInstance();

        text.setOnClickListener(v -> {
            startActivity(new Intent(register.this, MainActivity.class));
            finish();
        });

        register.setOnClickListener(v -> {
            String userName = name.getText().toString().trim();
            String userEmail = email.getText().toString().trim();
            String userPassword = password.getText().toString().trim();
            String userConfirmPassword = pass.getText().toString().trim();

            if (userName.isEmpty() || userEmail.isEmpty() || userPassword.isEmpty() || userConfirmPassword.isEmpty()) {
                Toast.makeText(register.this, "Please fill all details", Toast.LENGTH_SHORT).show();
            } else if (!userPassword.equals(userConfirmPassword)) {
                Toast.makeText(register.this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            } else if (!isValidPassword(userPassword)) {
                Toast.makeText(register.this, "Password must be at least 8 characters long and include a letter, digit, and special character.", Toast.LENGTH_LONG).show();
            } else {
                mAuth.createUserWithEmailAndPassword(userEmail, userPassword)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                String uid = mAuth.getCurrentUser().getUid();


                                DatabaseReference ref = FirebaseDatabase.getInstance().getReference("users");

                                HashMap<String, String> userMap = new HashMap<>();
                                userMap.put("name", userName);
                                userMap.put("email", userEmail);
                                userMap.put("uid", uid);

                                ref.child(uid).setValue(userMap)
                                        .addOnSuccessListener(unused -> {
                                            Toast.makeText(register.this, "Registration Successful & Data Saved", Toast.LENGTH_SHORT).show();
                                            startActivity(new Intent(register.this, MainActivity.class));
                                            finish();
                                        })
                                        .addOnFailureListener(e -> {
                                            Toast.makeText(register.this, "Registered, but failed to save user data", Toast.LENGTH_SHORT).show();
                                        });

                            } else {
                                Toast.makeText(register.this, "Registration Failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
            }
        });
    }

    private boolean isValidPassword(String password) {
        boolean hasLetter = false, hasDigit = false, hasSpecial = false;

        if (password.length() < 8) return false;

        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) hasLetter = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else if (!Character.isLetterOrDigit(c)) hasSpecial = true;
        }

        return hasLetter && hasDigit && hasSpecial;
    }
}
