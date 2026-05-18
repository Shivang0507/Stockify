package com.example.my_inventory_2;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class UserManagementActivity extends AppCompatActivity {

    private RecyclerView rv;
    private TextView emptyTv;
    private MemberAdapter adapter;
    private ArrayList<User> userList = new ArrayList<>();
    private DatabaseReference membersRef, usersRef;
    private String companyId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_management);

        Toolbar tb = findViewById(R.id.toolbar);
        tb.setNavigationOnClickListener(v -> finish());

        rv      = findViewById(R.id.usersRecyclerView);
        emptyTv = findViewById(R.id.emptyUsersTv);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) { finish(); return; }
        
        SessionManager sm = new SessionManager(this);
        companyId = sm.getCompanyId();
        if (companyId == null || !sm.isAdmin()) {
            Toast.makeText(this, "Admin access only", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        adapter = new MemberAdapter(this, userList, new MemberAdapter.OnMemberActionListener() {
            @Override
            public void onChangeRole(User user) {
                showRoleDialog(user);
            }

            @Override
            public void onRemove(User user) {
                confirmRemove(user);
            }
        });
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        membersRef = FirebaseDatabase.getInstance()
                .getReference("companies").child(companyId).child("members");
        usersRef = FirebaseDatabase.getInstance().getReference("users");

        loadUsers();
    }

    private void loadUsers() {
        membersRef.addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                userList.clear();
                for (DataSnapshot ds : snap.getChildren()) {
                    String uid = ds.getKey();
                    String role = ds.child("role").getValue(String.class);
                    // Fetch details from users node
                    if (uid != null) fetchUserDetails(uid, role);
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {}
        });
    }

    private void fetchUserDetails(String uid, String role) {
        usersRef.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                User u = snap.getValue(User.class);
                if (u != null) {
                    u.setUid(snap.getKey());
                    u.setRole(role);
                    // Avoid duplicates if listener triggers multiple times quickly
                    boolean exists = false;
                    for (int i=0; i<userList.size(); i++) {
                        if (userList.get(i).getUid().equals(u.getUid())) {
                            userList.set(i, u);
                            exists = true;
                            break;
                        }
                    }
                    if (!exists) userList.add(u);
                    
                    adapter.notifyDataSetChanged();
                    emptyTv.setVisibility(userList.isEmpty() ? View.VISIBLE : View.GONE);
                    rv.setVisibility(userList.isEmpty() ? View.GONE : View.VISIBLE);
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {}
        });
    }

    private void showRoleDialog(User user) {
        if (user.getUid().equals(FirebaseAuth.getInstance().getUid())) {
            Toast.makeText(this, "Cannot change your own role", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] roles = {"Admin", "Staff", "Viewer"};
        int currentRoleIdx = 1; // default staff
        if (SessionManager.ROLE_ADMIN.equals(user.getRole())) currentRoleIdx = 0;
        else if (SessionManager.ROLE_VIEWER.equals(user.getRole())) currentRoleIdx = 2;

        final int[] selected = {currentRoleIdx};

        new MaterialAlertDialogBuilder(this)
                .setTitle("Change Role - " + user.getName())
                .setSingleChoiceItems(roles, currentRoleIdx, (d, w) -> selected[0] = w)
                .setPositiveButton("Save", (d, w) -> {
                    String newRole = SessionManager.ROLE_STAFF;
                    if (selected[0] == 0) newRole = SessionManager.ROLE_ADMIN;
                    else if (selected[0] == 2) newRole = SessionManager.ROLE_VIEWER;

                    membersRef.child(user.getUid()).child("role").setValue(newRole);
                    usersRef.child(user.getUid()).child("role").setValue(newRole);
                    Toast.makeText(this, "Role updated", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmRemove(User user) {
        if (user.getUid().equals(FirebaseAuth.getInstance().getUid())) {
            Toast.makeText(this, "Cannot remove yourself", Toast.LENGTH_SHORT).show();
            return;
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Remove User")
                .setMessage("Remove " + user.getName() + " from the company?")
                .setPositiveButton("Remove", (d, w) -> {
                    membersRef.child(user.getUid()).removeValue();
                    usersRef.child(user.getUid()).child("companyId").removeValue();
                    usersRef.child(user.getUid()).child("role").removeValue();
                    Toast.makeText(this, "User removed", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
