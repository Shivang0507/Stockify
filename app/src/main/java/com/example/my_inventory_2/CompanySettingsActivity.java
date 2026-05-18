package com.example.my_inventory_2;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Random;

public class CompanySettingsActivity extends AppCompatActivity {

    private TextView companyNameTv, companyIdTv, inviteCodeTv;
    private ImageButton copyCompanyIdBtn;
    private MaterialButton copyInviteCodeBtn, shareInviteCodeBtn, regenerateCodeBtn;

    private String companyId;
    private String currentInviteCode = "";
    private DatabaseReference companyRef;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_settings);

        sessionManager = new SessionManager(this);
        companyId = sessionManager.getCompanyId();

        if (companyId == null || !RoleManager.isAdmin(this)) {
            Toast.makeText(this, "Access Denied. Admins Only.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        companyNameTv = findViewById(R.id.companyNameTv);
        companyIdTv = findViewById(R.id.companyIdTv);
        inviteCodeTv = findViewById(R.id.inviteCodeTv);
        copyCompanyIdBtn = findViewById(R.id.copyCompanyIdBtn);
        copyInviteCodeBtn = findViewById(R.id.copyInviteCodeBtn);
        shareInviteCodeBtn = findViewById(R.id.shareInviteCodeBtn);
        regenerateCodeBtn = findViewById(R.id.regenerateCodeBtn);

        companyIdTv.setText(companyId);
        companyNameTv.setText(sessionManager.getCompanyName());

        companyRef = FirebaseDatabase.getInstance().getReference("companies").child(companyId).child("info");

        loadCompanyDetails();

        copyCompanyIdBtn.setOnClickListener(v -> copyToClipboard("Company ID", companyId));
        copyInviteCodeBtn.setOnClickListener(v -> copyToClipboard("Invite Code", currentInviteCode));

        shareInviteCodeBtn.setOnClickListener(v -> shareInviteCode());
        regenerateCodeBtn.setOnClickListener(v -> showRegenerateConfirmation());
    }

    private void loadCompanyDetails() {
        companyRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Company company = snapshot.getValue(Company.class);
                if (company != null) {
                    companyNameTv.setText(company.getCompanyName());
                    currentInviteCode = company.getCompanyCode();
                    inviteCodeTv.setText(currentInviteCode);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CompanySettingsActivity.this, "Failed to load company details", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void copyToClipboard(String label, String text) {
        if (text == null || text.isEmpty()) {
            Toast.makeText(this, "Nothing to copy", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText(label, text);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, label + " copied to clipboard!", Toast.LENGTH_SHORT).show();
    }

    private void shareInviteCode() {
        if (currentInviteCode == null || currentInviteCode.isEmpty()) {
            Toast.makeText(this, "Invite code not available yet", Toast.LENGTH_SHORT).show();
            return;
        }
        String shareMsg = "Join our MyInventory workspace using invite code: " + currentInviteCode;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareMsg);
        startActivity(Intent.createChooser(shareIntent, "Share Invite Code"));
    }

    private void showRegenerateConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Regenerate Invite Code")
                .setMessage("Are you sure? The old invite code will be permanently invalidated immediately.")
                .setPositiveButton("Regenerate", (dialog, which) -> checkAndRegenerateCode())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void checkAndRegenerateCode() {
        String newCode = generateNewCode();
        DatabaseReference inviteCodesRef = FirebaseDatabase.getInstance().getReference("public_company_codes");

        // Verify uniqueness first
        inviteCodesRef.child(newCode).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Try again if collision occurs (extremely rare)
                    checkAndRegenerateCode();
                } else {
                    applyNewInviteCode(newCode);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CompanySettingsActivity.this, "Database error. Try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyNewInviteCode(String newCode) {
        String oldCode = currentInviteCode;
        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();

        java.util.Map<String, Object> childUpdates = new java.util.HashMap<>();

        // 1. Add new public code entry
        java.util.Map<String, String> publicCodeMap = new java.util.HashMap<>();
        publicCodeMap.put("companyId", companyId);
        publicCodeMap.put("companyName", sessionManager.getCompanyName());
        childUpdates.put("public_company_codes/" + newCode, publicCodeMap);

        // 2. Update code in company info node
        childUpdates.put("companies/" + companyId + "/info/companyCode", newCode);

        // 3. Delete old public code entry if it exists
        if (oldCode != null && !oldCode.isEmpty() && !oldCode.equals(newCode)) {
            childUpdates.put("public_company_codes/" + oldCode, null);
        }

        android.util.Log.d("INVITE_REGEN", "Executing atomic multi-path update. New: " + newCode + ", Old: " + oldCode);

        // Perform the single atomic write operation
        rootRef.updateChildren(childUpdates).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                android.util.Log.d("INVITE_REGEN", "Atomic multi-path update succeeded.");
                Toast.makeText(CompanySettingsActivity.this, "Invite code successfully regenerated!", Toast.LENGTH_SHORT).show();
            } else {
                Exception e = task.getException();
                android.util.Log.e("INVITE_REGEN", "Atomic update failed: " + (e != null ? e.getMessage() : "Unknown write error"), e);
                Toast.makeText(CompanySettingsActivity.this, "Failed to regenerate invite code: " + (e != null ? e.getMessage() : ""), Toast.LENGTH_LONG).show();
            }
        });
    }

    private String generateNewCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder code = new StringBuilder();
        Random rnd = new Random();
        for (int i = 0; i < 6; i++) {
            code.append(chars.charAt(rnd.nextInt(chars.length())));
        }
        return code.toString();
    }
}
