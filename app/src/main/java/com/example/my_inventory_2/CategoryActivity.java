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

public class CategoryActivity extends AppCompatActivity {

    RecyclerView rv;
    TextView emptyTv;
    CategoryAdapter adapter;
    ArrayList<Category> list = new ArrayList<>();
    DatabaseReference ref;
    String companyId;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_category);

        Toolbar tb = findViewById(R.id.toolbar);
        tb.setNavigationOnClickListener(v -> finish());

        rv      = findViewById(R.id.categoryRecyclerView);
        emptyTv = findViewById(R.id.emptyCategoryTv);
        ExtendedFloatingActionButton fab = findViewById(R.id.addCategoryFab);

        // Guard: auth + session
        if (FirebaseAuth.getInstance().getCurrentUser() == null) { finish(); return; }
        SessionManager sm = new SessionManager(this);
        companyId = sm.getCompanyId();
        if (companyId == null) { finish(); return; }

        // Only Admin/Staff may modify categories
        boolean canWrite = RoleManager.canWrite(this);
        if (!canWrite) fab.hide();

        ref = FirebaseDatabase.getInstance()
                .getReference("companies").child(companyId).child("categories");

        adapter = new CategoryAdapter(this, list, new CategoryAdapter.Listener() {
            @Override public void onEdit(Category cat) {
                if (!canWrite) {
                    Toast.makeText(CategoryActivity.this, "View-only access", Toast.LENGTH_SHORT).show();
                    return;
                }
                showDialog(cat);
            }
            @Override public void onDelete(Category cat) {
                if (!RoleManager.canDelete(CategoryActivity.this)) {
                    Toast.makeText(CategoryActivity.this, "Admin only", Toast.LENGTH_SHORT).show();
                    return;
                }
                deleteCategory(cat);
            }
        });
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        fab.setOnClickListener(v -> showDialog(null));
        loadCategories();
    }

    private void loadCategories() {
        ref.addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                list.clear();
                for (DataSnapshot ds : snap.getChildren()) {
                    Category c = ds.getValue(Category.class);
                    if (c != null) { c.setId(ds.getKey()); list.add(c); }
                }
                adapter.notifyDataSetChanged();
                emptyTv.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                rv.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {}
        });
    }

    private void showDialog(Category existing) {
        View view = getLayoutInflater().inflate(R.layout.dialog_add_category, null);
        TextInputEditText et = view.findViewById(R.id.categoryNameEt);
        if (existing != null) et.setText(existing.getName());

        new MaterialAlertDialogBuilder(this)
                .setTitle(existing == null ? "Add Category" : "Edit Category")
                .setView(view)
                .setPositiveButton("Save", (d, w) -> {
                    String name = et.getText() != null ? et.getText().toString().trim() : "";
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Enter category name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (existing == null) {
                        String id = ref.push().getKey();
                        if (id == null) return;
                        Category cat = new Category(id, name, System.currentTimeMillis());
                        ref.child(id).setValue(cat);
                    } else {
                        ref.child(existing.getId()).child("name").setValue(name);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteCategory(Category cat) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Category")
                .setMessage("Delete \"" + cat.getName() + "\"?")
                .setPositiveButton("Delete", (d, w) -> ref.child(cat.getId()).removeValue())
                .setNegativeButton("Cancel", null).show();
    }
}
