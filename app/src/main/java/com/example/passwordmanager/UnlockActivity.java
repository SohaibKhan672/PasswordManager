package com.example.passwordmanager;

import android.content.Intent;
import android.os.Bundle;
import android.util.Base64;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.FirebaseAuth;

// Shown every time the app starts or locks. The user types the master password.
public class UnlockActivity extends AppCompatActivity {

    LinearLayout cardUnlock;
    TextView tvAccount, tvError, btnForgot, btnSignOut;
    EditText etMaster;
    ImageView ivEye;
    Button btnUnlock;

    // vault info loaded from the cloud
    boolean vaultLoaded = false;
    byte[] salt;
    int iterations;
    String verifier;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!Session.isSignedIn()) {
            Session.goToLockScreen(this);
            return;
        }

        setContentView(R.layout.activity_unlock);

        cardUnlock = findViewById(R.id.cardUnlock);
        tvAccount = findViewById(R.id.tvAccount);
        tvError = findViewById(R.id.tvError);
        btnForgot = findViewById(R.id.btnForgot);
        btnSignOut = findViewById(R.id.btnSignOut);
        etMaster = findViewById(R.id.etMaster);
        ivEye = findViewById(R.id.ivEye);
        btnUnlock = findViewById(R.id.btnUnlock);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String name = user.getDisplayName();
        String who = (name != null && !name.isEmpty()) ? name : user.getEmail();
        tvAccount.setText("Signed in as " + who);

        Ui.setupPasswordToggle(etMaster, ivEye);

        btnUnlock.setOnClickListener(v -> {
            if (vaultLoaded) {
                unlock();
            } else {
                loadVaultInfo();   // the first attempt failed (no internet?), try again
            }
        });

        etMaster.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE && vaultLoaded) {
                unlock();
                return true;
            }
            return false;
        });

        btnForgot.setOnClickListener(v -> askToEraseVault());

        btnSignOut.setOnClickListener(v -> {
            Session.signOut();
            Session.goToLockScreen(this);
        });

        loadVaultInfo();
    }

    // Reads the salt and the check message from the cloud
    private void loadVaultInfo() {
        Ui.hide(tvError);
        Ui.setBusy(btnUnlock, true, "Loading...", "Unlock");

        FirebaseHelper.userDoc().get()
                .addOnSuccessListener(doc -> {
                    String saltText = doc.getString("salt");
                    String verifierText = doc.getString("verifier");
                    Long iterationsValue = doc.getLong("iterations");

                    if (saltText == null || verifierText == null || iterationsValue == null) {
                        // no vault yet (the user left during sign up): create the master password
                        startActivity(new Intent(this, MasterPasswordActivity.class));
                        finish();
                        return;
                    }

                    salt = Base64.decode(saltText, Base64.NO_WRAP);
                    iterations = iterationsValue.intValue();
                    verifier = verifierText;
                    vaultLoaded = true;
                    Ui.setBusy(btnUnlock, false, "Loading...", "Unlock");
                })
                .addOnFailureListener(e -> {
                    vaultLoaded = false;
                    Ui.setBusy(btnUnlock, false, "Loading...", "Try Again");
                    Ui.showError(tvError, "Could not connect. Check your internet connection.");
                });
    }

    private void unlock() {
        Ui.hide(tvError);
        String master = etMaster.getText().toString();
        if (master.isEmpty()) {
            Ui.showError(tvError, "Enter your master password.");
            return;
        }

        Ui.hideKeyboard(this);
        Ui.setBusy(btnUnlock, true, "Unlocking...", "Unlock");

        // copies for the background thread
        byte[] saltCopy = salt;
        int iterationsCopy = iterations;
        String verifierCopy = verifier;

        new Thread(() -> {
            CryptoHelper.deriveKey(master, saltCopy, iterationsCopy);
            boolean correct = CryptoHelper.checkVerifier(verifierCopy);

            runOnUiThread(() -> {
                if (correct) {
                    Session.goHome(this);
                } else {
                    CryptoHelper.lock();
                    Ui.setBusy(btnUnlock, false, "Unlocking...", "Unlock");
                    Ui.showError(tvError, "Incorrect master password.");
                    etMaster.setText("");
                    Anim.shake(cardUnlock);
                }
            });
        }).start();
    }

    private void askToEraseVault() {
        new AlertDialog.Builder(this)
                .setTitle("Forgot Master Password?")
                .setMessage("Your passwords are encrypted with your master password, so nobody "
                        + "(including us) can recover it.\n\nYou can erase your vault and start again. "
                        + "All saved passwords will be permanently deleted.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Erase Vault", (dialog, which) -> eraseVault())
                .show();
    }

    private void eraseVault() {
        Ui.setBusy(btnUnlock, true, "Erasing...", "Unlock");
        VaultRepository.eraseVault()
                .addOnSuccessListener(unused -> {
                    startActivity(new Intent(this, MasterPasswordActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    Ui.setBusy(btnUnlock, false, "Erasing...", "Unlock");
                    Ui.showError(tvError, "Could not erase the vault. Check your internet connection.");
                });
    }
}
