package com.example.my_inventory_2;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Random;

public class SignupActivity extends AppCompatActivity {

    private TextInputEditText nameEditText, emailEditText, passwordEditText, companyNameEditText, companyCodeEditText;
    private TextInputLayout companyNameLayout, companyCodeLayout;
    private RadioGroup companyActionRg;
    private MaterialButton signupButton;
    
    private FirebaseAuth mAuth;
    private DatabaseReference db;
    private SessionManager sessionManager;

    private boolean isRegisteringCompany = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseDatabase.getInstance().getReference();
        sessionManager = new SessionManager(this);

        nameEditText = findViewById(R.id.nameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        companyNameEditText = findViewById(R.id.companyNameEditText);
        companyCodeEditText = findViewById(R.id.companyCodeEditText);
        
        companyNameLayout = findViewById(R.id.companyNameLayout);
        companyCodeLayout = findViewById(R.id.companyCodeLayout);
        companyActionRg = findViewById(R.id.companyActionRg);
        signupButton = findViewById(R.id.signupButton);

        companyActionRg.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbRegisterCompany) {
                isRegisteringCompany = true;
                companyNameLayout.setVisibility(View.VISIBLE);
                companyCodeLayout.setVisibility(View.GONE);
            } else {
                isRegisteringCompany = false;
                companyNameLayout.setVisibility(View.GONE);
                companyCodeLayout.setVisibility(View.VISIBLE);
            }
        });

        signupButton.setOnClickListener(v -> handleSignup());
    }

    private void handleSignup() {
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString();

        if (name.isEmpty() || email.isEmpty() || password.length() < 6) {
            Toast.makeText(this, "Please fill all basic details properly (password min 6 chars).", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Valid email required.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isRegisteringCompany) {
            String companyName = companyNameEditText.getText().toString().trim();
            if (companyName.isEmpty()) {
                companyNameLayout.setError("Company name required");
                return;
            }
            companyNameLayout.setError(null);
            registerNewCompany(name, email, password, companyName);
        } else {
            String companyCode = companyCodeEditText.getText().toString().trim().toUpperCase();
            if (companyCode.isEmpty()) {
                companyCodeLayout.setError("Company code required");
                return;
            }
            companyCodeLayout.setError(null);
            joinExistingCompany(name, email, password, companyCode);
        }
    }

    private void registerNewCompany(String name, String email, String password, String companyName) {
        signupButton.setEnabled(false);
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser fbUser = mAuth.getCurrentUser();
                        if (fbUser != null) {
                            String uid = fbUser.getUid();
                            String companyId = db.child("companies").push().getKey();
                            String companyCode = generateCompanyCode();

                            // 1. Create Company Info
                            Company comp = new Company(companyId, companyName, companyCode, uid, System.currentTimeMillis(), "");
                            db.child("companies").child(companyId).child("info").setValue(comp);

                            // 2. Create Company Settings (defaults)
                            CompanySettings settings = new CompanySettings();
                            db.child("companies").child(companyId).child("settings").setValue(settings);

                            // 3. Create Member
                            CompanyMember member = new CompanyMember(uid, SessionManager.ROLE_ADMIN, "active", System.currentTimeMillis());
                            db.child("companies").child(companyId).child("members").child(uid).setValue(member);

                            // 4. Create User Node
                            User user = new User(uid, name, email, companyId, SessionManager.ROLE_ADMIN);
                            db.child("users").child(uid).setValue(user);

                            // 5. Store Invite Code in public_company_codes node
                            java.util.Map<String, String> publicCodeMap = new java.util.HashMap<>();
                            publicCodeMap.put("companyId", companyId);
                            publicCodeMap.put("companyName", companyName);
                            db.child("public_company_codes").child(companyCode).setValue(publicCodeMap);

                            // Save Session locally
                            sessionManager.saveSession(uid, companyId, companyName, SessionManager.ROLE_ADMIN, name);

                            Toast.makeText(this, "Company created! Code: " + companyCode, Toast.LENGTH_LONG).show();
                            goToDashboard();
                        }
                    } else {
                        signupButton.setEnabled(true);
                        Toast.makeText(this, "Signup failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void joinExistingCompany(String name, String email, String password, String companyCode) {
        signupButton.setEnabled(false);
        android.util.Log.d("JOIN_FLOW", "STEP 1: Creating Firebase Auth user first with email: " + email);
        
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser fbUser = mAuth.getCurrentUser();
                        if (fbUser != null) {
                            String uid = fbUser.getUid();
                            android.util.Log.d("JOIN_FLOW", "STEP 1 SUCCESS: Auth user created successfully. UID: " + uid);
                            
                            // Step 2: Now that the user is successfully authenticated, we query the code securely using their auth token!
                            verifyInviteCodeAndFinish(fbUser, uid, name, email, companyCode);
                        }
                    } else {
                        signupButton.setEnabled(true);
                        android.util.Log.e("JOIN_FLOW", "STEP 1 FAILED: Auth registration failed: " + task.getException().getMessage());
                        Toast.makeText(SignupActivity.this, "Signup failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void verifyInviteCodeAndFinish(FirebaseUser fbUser, String uid, String name, String email, String companyCode) {
        String codesPath = "public_company_codes/" + companyCode;
        android.util.Log.d("JOIN_FLOW", "STEP 2: Reading path with auth token: " + codesPath);
        
        db.child("public_company_codes").child(companyCode).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String companyId = snapshot.child("companyId").getValue(String.class);
                    String companyName = snapshot.child("companyName").getValue(String.class);
                    android.util.Log.d("JOIN_FLOW", "STEP 2 SUCCESS: Invite code verified successfully. CompanyID: " + companyId + ", CompanyName: " + companyName);
                    
                    // Step 3: Write user profile and membership
                    saveUserProfileAndMember(uid, name, email, companyId, companyName);
                } else {
                    android.util.Log.e("JOIN_FLOW", "STEP 2 FAILED: Invite code " + companyCode + " is invalid. Deleting temporary auth account...");
                    deleteAuthAccountAndShowError(fbUser, "Invalid Invite Code");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                android.util.Log.e("JOIN_FLOW", "STEP 2 CANCELLED: DB permission error: " + error.getMessage());
                deleteAuthAccountAndShowError(fbUser, "Database error: " + error.getMessage());
            }
        });
    }

    private void deleteAuthAccountAndShowError(FirebaseUser fbUser, String errorMessage) {
        fbUser.delete().addOnCompleteListener(task -> {
            signupButton.setEnabled(true);
            companyCodeLayout.setError(errorMessage);
            Toast.makeText(SignupActivity.this, errorMessage, Toast.LENGTH_LONG).show();
        });
    }

    private void saveUserProfileAndMember(String uid, String name, String email, String companyId, String companyName) {
        // 1. Create User Node first (so backend auth and tenancy maps match immediately)
        User user = new User(uid, name, email, companyId, SessionManager.ROLE_STAFF);
        String userPath = "users/" + uid;
        android.util.Log.d("JOIN_FLOW", "STEP 3: Writing user profile to path: " + userPath);
        
        db.child("users").child(uid).setValue(user).addOnCompleteListener(userTask -> {
            if (userTask.isSuccessful()) {
                android.util.Log.d("JOIN_FLOW", "STEP 3 SUCCESS: Mapped users/" + uid + " successfully.");
                
                // 2. Create Member entry in company's secure directory
                CompanyMember member = new CompanyMember(uid, SessionManager.ROLE_STAFF, "active", System.currentTimeMillis());
                String memberPath = "companies/" + companyId + "/members/" + uid;
                android.util.Log.d("JOIN_FLOW", "STEP 4: Writing member entry to path: " + memberPath);
                
                db.child("companies").child(companyId).child("members").child(uid).setValue(member)
                        .addOnCompleteListener(memberTask -> {
                            if (memberTask.isSuccessful()) {
                                android.util.Log.d("JOIN_FLOW", "STEP 4 SUCCESS: Joined company directory successfully.");
                                
                                // Save Session locally
                                sessionManager.saveSession(uid, companyId, companyName, SessionManager.ROLE_STAFF, name);
                                android.util.Log.d("JOIN_FLOW", "STEP 5 SUCCESS: SessionManager saved locally.");
                                Toast.makeText(SignupActivity.this, "Joined " + companyName + " successfully!", Toast.LENGTH_SHORT).show();
                                goToDashboard();
                            } else {
                                signupButton.setEnabled(true);
                                Exception e = memberTask.getException();
                                android.util.Log.e("JOIN_FLOW", "STEP 4 FAILED on path " + memberPath + ": " + (e != null ? e.getMessage() : "Unknown write error"), e);
                                Toast.makeText(SignupActivity.this, "Failed to join company workspace directory", Toast.LENGTH_LONG).show();
                            }
                        });
            } else {
                signupButton.setEnabled(true);
                Exception e = userTask.getException();
                android.util.Log.e("JOIN_FLOW", "STEP 3 FAILED on path " + userPath + ": " + (e != null ? e.getMessage() : "Unknown write error"), e);
                Toast.makeText(SignupActivity.this, "Failed to save user profile details", Toast.LENGTH_LONG).show();
            }
        });
    }

    private String generateCompanyCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder code = new StringBuilder();
        Random rnd = new Random();
        for (int i = 0; i < 6; i++) {
            code.append(chars.charAt(rnd.nextInt(chars.length())));
        }
        return code.toString();
    }

    private void goToDashboard() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
