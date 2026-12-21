package com.example.passwordmanager;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin, btnRegister;
    TextView tvSubtitle;
    LinearLayout cardLogin;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        tvSubtitle = findViewById(R.id.tvSubtitle);
        cardLogin = findViewById(R.id.cardLogin);
        auth = FirebaseAuth.getInstance();

        btnLogin.setOnClickListener(v -> login());
        btnRegister.setOnClickListener(v -> register());
    }

    // Already signed in before? Then this is just an "unlock" screen.
    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser user = auth.getCurrentUser();
        if (user != null && user.getEmail() != null) {
            etEmail.setText(user.getEmail());
            tvSubtitle.setText("Enter your password to unlock");
            btnLogin.setText("Unlock");
            etPassword.requestFocus();
        }
    }

    private void login() {
        if (!inputIsValid()) return;
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        btnLogin.setEnabled(false);
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    // make the encryption key from the password
                    CryptoHelper.unlock(password, result.getUser().getUid());
                    openMain();
                })
                .addOnFailureListener(e -> {
                    btnLogin.setEnabled(true);
                    Anim.shake(cardLogin);
                    Toast.makeText(this, "Login failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void register() {
        if (!inputIsValid()) return;
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    CryptoHelper.unlock(password, result.getUser().getUid());
                    Toast.makeText(this, "Account created", Toast.LENGTH_SHORT).show();
                    openMain();
                })
                .addOnFailureListener(e -> {
                    Anim.shake(cardLogin);
                    Toast.makeText(this, "Register failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private boolean inputIsValid() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            return false;
        }
        if (password.length() < 6) {
            etPassword.setError("At least 6 characters");
            return false;
        }
        return true;
    }

    private void openMain() {
        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }
}