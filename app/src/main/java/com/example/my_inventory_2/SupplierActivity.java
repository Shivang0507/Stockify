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
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;

public class SupplierActivity extends AppCompatActivity {

    RecyclerView rv;
    TextView emptyTv;
    SupplierAdapter adapter;
    ArrayList<Supplier> list = new ArrayList<>();
    DatabaseReference ref;
    String companyId;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_supplier);

        Toolbar tb = findViewById(R.id.toolbar);
        tb.setNavigationOnClickListener(v -> finish());

        rv      = findViewById(R.id.supplierRecyclerView);
        emptyTv = findViewById(R.id.emptySupplierTv);
        ExtendedFloatingActionButton fab = findViewById(R.id.addSupplierFab);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) { finish(); return; }
        SessionManager sm = new SessionManager(this);
        companyId = sm.getCompanyId();
        if (companyId == null) { finish(); return; }

        boolean canWrite = RoleManager.canWrite(this);
        if (!canWrite) fab.hide();

        ref = FirebaseDatabase.getInstance()
                .getReference("companies").child(companyId).child("suppliers");

        adapter = new SupplierAdapter(this, list, new SupplierAdapter.Listener() {
            @Override public void onEdit(Supplier s) {
                if (!canWrite) {
                    Toast.makeText(SupplierActivity.this, "View-only access", Toast.LENGTH_SHORT).show();
                    return;
                }
                showDialog(s);
            }
            @Override public void onDelete(Supplier s) {
                if (!RoleManager.canDelete(SupplierActivity.this)) {
                    Toast.makeText(SupplierActivity.this, "Admin only", Toast.LENGTH_SHORT).show();
                    return;
                }
                deleteSupplier(s);
            }
        });
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        fab.setOnClickListener(v -> showDialog(null));
        loadSuppliers();
    }

    private void loadSuppliers() {
        ref.addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                list.clear();
                for (DataSnapshot ds : snap.getChildren()) {
                    Supplier s = ds.getValue(Supplier.class);
                    if (s != null) { s.setId(ds.getKey()); list.add(s); }
                }
                adapter.notifyDataSetChanged();
                emptyTv.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                rv.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {}
        });
    }

    private void showDialog(Supplier existing) {
        View view = getLayoutInflater().inflate(R.layout.dialog_add_supplier, null);
        TextInputEditText nameEt    = view.findViewById(R.id.supplierDialogName);
        TextInputEditText phoneEt   = view.findViewById(R.id.supplierDialogPhone);
        TextInputEditText emailEt   = view.findViewById(R.id.supplierDialogEmail);
        TextInputEditText addressEt = view.findViewById(R.id.supplierDialogAddress);

        if (existing != null) {
            nameEt.setText(existing.getName());
            phoneEt.setText(existing.getPhone());
            emailEt.setText(existing.getEmail());
            addressEt.setText(existing.getAddress());
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle(existing == null ? "Add Supplier" : "Edit Supplier")
                .setView(view)
                .setPositiveButton("Save", (d, w) -> {
                    String name = nameEt.getText() != null
                            ? nameEt.getText().toString().trim() : "";
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Enter supplier name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String id = existing == null ? ref.push().getKey() : existing.getId();
                    if (id == null) return;
                    Supplier sup = new Supplier(id, name,
                            text(phoneEt), text(emailEt), text(addressEt),
                            existing == null ? System.currentTimeMillis() : existing.getCreatedAt());
                    ref.child(id).setValue(sup);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String text(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void deleteSupplier(Supplier s) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Supplier")
                .setMessage("Delete \"" + s.getName() + "\"?")
                .setPositiveButton("Delete", (d, w) -> ref.child(s.getId()).removeValue())
                .setNegativeButton("Cancel", null).show();
    }
}
