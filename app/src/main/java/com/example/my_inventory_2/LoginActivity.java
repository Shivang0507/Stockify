package com.example.my_inventory_2;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LoginActivity extends AppCompatActivity {

    TextInputEditText emailEt, passEt;
    MaterialButton loginBtn, gotoSignup;
    ProgressBar pb;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        emailEt    = findViewById(R.id.emailEt);
        passEt     = findViewById(R.id.passwordEt);
        loginBtn   = findViewById(R.id.loginBtn);
        gotoSignup = findViewById(R.id.goToSignupBtn);
        pb         = findViewById(R.id.progressBar);

        // If already logged-in with a valid session, skip login
        SessionManager sm = new SessionManager(this);
        if (mAuth.getCurrentUser() != null && sm.hasCompany()) {
            goToDashboard();
            return;
        }

        loginBtn.setOnClickListener(v -> login());
        gotoSignup.setOnClickListener(v ->
                startActivity(new Intent(this, SignupActivity.class)));
    }

    private void login() {
        String email = emailEt.getText().toString().trim();
        String pass  = passEt.getText().toString().trim();

        if (email.isEmpty()) { emailEt.setError("Required"); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEt.setError("Invalid email"); return;
        }
        if (pass.length() < 6) { passEt.setError("Min 6 characters"); return; }

        pb.setVisibility(View.VISIBLE);
        loginBtn.setEnabled(false);

        mAuth.signInWithEmailAndPassword(email, pass).addOnCompleteListener(t -> {
            if (t.isSuccessful() && mAuth.getCurrentUser() != null) {
                String uid = mAuth.getCurrentUser().getUid();
                // Always re-fetch session from Firebase on login for multi-device support
                fetchSessionAndProceed(uid);
            } else {
                pb.setVisibility(View.GONE);
                loginBtn.setEnabled(true);
                String msg = t.getException() != null ? t.getException().getMessage() : "Login failed";
                Toast.makeText(this, "Login failed: " + msg, Toast.LENGTH_LONG).show();
            }
        });
    }

    /** Reads users/{uid} from Firebase, saves session, then goes to Dashboard. */
    private void fetchSessionAndProceed(String uid) {
        FirebaseDatabase.getInstance().getReference("users").child(uid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        pb.setVisibility(View.GONE);
                        loginBtn.setEnabled(true);

                        User user = snapshot.getValue(User.class);
                        if (user == null || user.getCompanyId() == null) {
                            Toast.makeText(LoginActivity.this,
                                    "Account not linked to a company. Contact admin.",
                                    Toast.LENGTH_LONG).show();
                            mAuth.signOut();
                            return;
                        }

                        // Fetch company name then save session
                        String companyId = user.getCompanyId();
                        FirebaseDatabase.getInstance()
                                .getReference("companies").child(companyId)
                                .child("info").child("companyName")
                                .addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snap) {
                                        String companyName = snap.exists()
                                                ? snap.getValue(String.class)
                                                : "My Company";
                                        new SessionManager(LoginActivity.this).saveSession(
                                                uid, companyId, companyName,
                                                user.getRole(), user.getName());
                                        goToDashboard();
                                    }
                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {
                                        // Fallback with cached company name
                                        new SessionManager(LoginActivity.this).saveSession(
                                                uid, companyId, "My Company",
                                                user.getRole(), user.getName());
                                        goToDashboard();
                                    }
                                });
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        pb.setVisibility(View.GONE);
                        loginBtn.setEnabled(true);
                        Toast.makeText(LoginActivity.this,
                                "Could not fetch account info. Try again.",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void goToDashboard() {
        Intent i = new Intent(this, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
