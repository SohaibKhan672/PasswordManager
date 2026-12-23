package com.example.passwordmanager;

import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

// Step 2 of sign up: the user creates a MASTER PASSWORD.
// It is never sent anywhere. It only makes the encryption key on this phone.
public class MasterPasswordActivity extends AppCompatActivity {

    LinearLayout cardMaster;
    TextView btnCancel, tvStrength, tvError;
    EditText etMaster, etConfirm;
    ImageView ivEye, ivEyeConfirm;
    CheckBox cbUnderstand;
    Button btnCreate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!Session.isSignedIn()) {
            Session.goToLockScreen(this);
            return;
        }

        setContentView(R.layout.activity_master_password);

        cardMaster = findViewById(R.id.cardMaster);
        btnCancel = findViewById(R.id.btnCancel);
        etMaster = findViewById(R.id.etMaster);
        etConfirm = findViewById(R.id.etConfirm);
        ivEye = findViewById(R.id.ivEye);
        ivEyeConfirm = findViewById(R.id.ivEyeConfirm);
        tvStrength = findViewById(R.id.tvStrength);
        tvError = findViewById(R.id.tvError);
        cbUnderstand = findViewById(R.id.cbUnderstand);
        btnCreate = findViewById(R.id.btnCreate);

        Ui.setupPasswordToggle(etMaster, ivEye);
        Ui.setupPasswordToggle(etConfirm, ivEyeConfirm);
        Ui.attachStrength(etMaster, tvStrength);

        // Cancel = sign out and go back to the Sign In screen
        btnCancel.setOnClickListener(v -> {
            Session.signOut();
            Session.goToLockScreen(this);
        });

        btnCreate.setOnClickListener(v -> createVault());
    }

    private void createVault() {
        Ui.hide(tvError);
        String master = etMaster.getText().toString();
        String confirm = etConfirm.getText().toString();

        if (master.length() < 8) {
            Ui.showError(tvError, "Your master password must be at least 8 characters.");
            return;
        }
        String weak = SecurityChecker.weakReason(master);
        if (weak != null) {
            Ui.showError(tvError, "Choose a stronger master password (" + weak + ").");
            return;
        }
        if (!master.equals(confirm)) {
            Ui.showError(tvError, "The passwords do not match.");
            Anim.shake(cardMaster);
            return;
        }
        if (!cbUnderstand.isChecked()) {
            Ui.showError(tvError, "Please confirm that you understand the warning above.");
            return;
        }

        Ui.hideKeyboard(this);
        Ui.setBusy(btnCreate, true, "Creating Vault...", "Create Vault");

        // The key calculation is slow on purpose, so it runs in the background
        new Thread(() -> {
            byte[] salt = CryptoHelper.newSalt();
            int iterations = CryptoHelper.defaultIterations();
            CryptoHelper.deriveKey(master, salt, iterations);
            String verifier = CryptoHelper.makeVerifier();

            runOnUiThread(() -> saveVaultInfo(salt, iterations, verifier));
        }).start();
    }

    // Saves the salt and a "check message" (not the key!) so we can verify the password later
    private void saveVaultInfo(byte[] salt, int iterations, String verifier) {
        Map<String, Object> data = new HashMap<>();
        data.put("salt", Base64.encodeToString(salt, Base64.NO_WRAP));
        data.put("iterations", iterations);
        data.put("verifier", verifier);

        FirebaseHelper.userDoc().set(data, SetOptions.merge())
                .addOnSuccessListener(unused -> Session.goHome(this))
                .addOnFailureListener(e -> {
                    CryptoHelper.lock();
                    Ui.setBusy(btnCreate, false, "Creating Vault...", "Create Vault");
                    Ui.showError(tvError, "Could not save. Check your internet connection.");
                });
    }
}
