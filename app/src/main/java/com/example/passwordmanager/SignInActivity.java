package com.example.passwordmanager;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

// First screen of the app (launcher). Email + password sign in.
public class SignInActivity extends AppCompatActivity {

    LinearLayout cardLogin;
    EditText etEmail, etPassword;
    ImageView ivEye;
    TextView btnForgot, btnGoSignUp, tvError;
    Button btnSignIn;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();

        // Already signed in? Then we only need the master password.
        if (auth.getCurrentUser() != null) {
            startActivity(new Intent(this, UnlockActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_sign_in);

        cardLogin = findViewById(R.id.cardLogin);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        ivEye = findViewById(R.id.ivEye);
        btnForgot = findViewById(R.id.btnForgot);
        btnGoSignUp = findViewById(R.id.btnGoSignUp);
        tvError = findViewById(R.id.tvError);
        btnSignIn = findViewById(R.id.btnSignIn);

        Ui.setupPasswordToggle(etPassword, ivEye);

        btnSignIn.setOnClickListener(v -> signIn());
        btnForgot.setOnClickListener(v -> sendResetEmail());
        btnGoSignUp.setOnClickListener(v -> startActivity(new Intent(this, SignUpActivity.class)));

        // "Done" key on the keyboard also signs in
        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                signIn();
                return true;
            }
            return false;
        });
    }

    private void signIn() {
        Ui.hide(tvError);
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Ui.showError(tvError, "Enter a valid email address.");
            return;
        }
        if (password.isEmpty()) {
            Ui.showError(tvError, "Enter your password.");
            return;
        }

        Ui.hideKeyboard(this);
        Ui.setBusy(btnSignIn, true, "Signing In...", "Sign In");

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    startActivity(new Intent(this, UnlockActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    Ui.setBusy(btnSignIn, false, "Signing In...", "Sign In");
                    Ui.showError(tvError, AuthErrors.message(e));
                    Anim.shake(cardLogin);
                });
    }

    // "Forgot Password?" sends a reset link to the email typed above
    private void sendResetEmail() {
        Ui.hide(tvError);
        String email = etEmail.getText().toString().trim();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Ui.showError(tvError, "Type your email in the box above, then tap Forgot Password.");
            return;
        }

        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> Ui.showSuccess(tvError,
                        "If an account exists for " + email + ", a reset link has been sent."))
                .addOnFailureListener(e -> Ui.showError(tvError, AuthErrors.message(e)));
    }
}
