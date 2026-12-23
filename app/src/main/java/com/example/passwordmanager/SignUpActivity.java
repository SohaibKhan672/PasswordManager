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
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

// Create an account. After this, the user creates a master password.
public class SignUpActivity extends AppCompatActivity {

    LinearLayout btnBack, cardSignUp;
    EditText etName, etEmail, etPassword, etConfirm;
    ImageView ivEye, ivEyeConfirm;
    TextView tvStrength, tvError, btnGoSignIn;
    Button btnCreate;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        auth = FirebaseAuth.getInstance();

        btnBack = findViewById(R.id.btnBack);
        cardSignUp = findViewById(R.id.cardSignUp);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        ivEye = findViewById(R.id.ivEye);
        ivEyeConfirm = findViewById(R.id.ivEyeConfirm);
        tvStrength = findViewById(R.id.tvStrength);
        tvError = findViewById(R.id.tvError);
        btnGoSignIn = findViewById(R.id.btnGoSignIn);
        btnCreate = findViewById(R.id.btnCreate);

        Ui.setupPasswordToggle(etPassword, ivEye);
        Ui.setupPasswordToggle(etConfirm, ivEyeConfirm);
        Ui.attachStrength(etPassword, tvStrength);

        btnBack.setOnClickListener(v -> finish());
        btnGoSignIn.setOnClickListener(v -> finish());
        btnCreate.setOnClickListener(v -> createAccount());

        etConfirm.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                createAccount();
                return true;
            }
            return false;
        });
    }

    private void createAccount() {
        Ui.hide(tvError);
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirm = etConfirm.getText().toString();

        if (name.isEmpty()) {
            Ui.showError(tvError, "Enter your name.");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Ui.showError(tvError, "Enter a valid email address.");
            return;
        }
        if (password.length() < 8) {
            Ui.showError(tvError, "Your password must be at least 8 characters.");
            return;
        }
        if (!password.equals(confirm)) {
            Ui.showError(tvError, "The passwords do not match.");
            Anim.shake(cardSignUp);
            return;
        }

        Ui.hideKeyboard(this);
        Ui.setBusy(btnCreate, true, "Creating Account...", "Create Account");

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    // save the name on the account, then continue (even if saving the name fails)
                    FirebaseUser user = result.getUser();
                    UserProfileChangeRequest request = new UserProfileChangeRequest.Builder()
                            .setDisplayName(name)
                            .build();
                    user.updateProfile(request).addOnCompleteListener(task -> goToMasterPassword());
                })
                .addOnFailureListener(e -> {
                    Ui.setBusy(btnCreate, false, "Creating Account...", "Create Account");
                    Ui.showError(tvError, AuthErrors.message(e));
                    Anim.shake(cardSignUp);
                });
    }

    private void goToMasterPassword() {
        Intent intent = new Intent(this, MasterPasswordActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
