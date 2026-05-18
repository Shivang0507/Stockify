package com.example.my_inventory_2;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class ViewProductsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ProductAdapter adapter;
    ArrayList<Product> fullList     = new ArrayList<>();
    ArrayList<Product> filteredList = new ArrayList<>();
    DatabaseReference databaseReference;
    TextInputEditText searchEt;
    MaterialButton exportBtn;
    TextView emptyTv;
    String companyId;
    private int currentSort = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_products);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recyclerView);
        searchEt     = findViewById(R.id.searchEt);
        exportBtn    = findViewById(R.id.exportBtn);
        emptyTv      = findViewById(R.id.emptyProductsTv);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class)); finish(); return;
        }
        SessionManager sm = new SessionManager(this);
        companyId = sm.getCompanyId();
        if (companyId == null) { finish(); return; }

        boolean canDelete = RoleManager.canDelete(this);
        boolean canWrite  = RoleManager.canWrite(this);

        adapter = new ProductAdapter(this, filteredList,
                new ProductAdapter.OnProductActionListener() {
                    @Override public void onEdit(Product p) {
                        if (!canWrite) {
                            Toast.makeText(ViewProductsActivity.this,
                                    "View-only access", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        Intent i = new Intent(ViewProductsActivity.this, EditProductActivity.class);
                        i.putExtra("productId", p.getId());
                        startActivity(i);
                    }
                    @Override public void onDelete(Product p) {
                        if (!canDelete) {
                            Toast.makeText(ViewProductsActivity.this,
                                    "Admin only", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        confirmDelete(p);
                    }
                    @Override public void onStock(Product p) {
                        if (!canWrite) {
                            Toast.makeText(ViewProductsActivity.this,
                                    "View-only access", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        StockManager.showStockDialog(ViewProductsActivity.this, p, null, null);
                    }
                });
        adapter.setCanDelete(canDelete);
        recyclerView.setAdapter(adapter);

        databaseReference = FirebaseDatabase.getInstance()
                .getReference("companies").child(companyId).child("products");

        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                fullList.clear();
                for (DataSnapshot ds : snap.getChildren()) {
                    Product p = ds.getValue(Product.class);
                    // Filter soft-deleted
                    if (p != null && !p.isDeleted()) {
                        p.setId(ds.getKey());
                        fullList.add(p);
                    }
                }
                applyFilterAndSort(searchEt.getText() != null
                        ? searchEt.getText().toString() : "");
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {
                Toast.makeText(ViewProductsActivity.this,
                        "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        searchEt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                applyFilterAndSort(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        exportBtn.setOnClickListener(v -> exportToCsv());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Sort & Filter").setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == 1) showSortDialog();
        return super.onOptionsItemSelected(item);
    }

    private void showSortDialog() {
        String[] options = {"Default", "Low Stock First", "Qty: Low → High",
                "Price: Low → High", "Name: A → Z"};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Sort Products")
                .setSingleChoiceItems(options, currentSort, (d, w) -> currentSort = w)
                .setPositiveButton("Apply", (d, w) ->
                        applyFilterAndSort(searchEt.getText() != null
                                ? searchEt.getText().toString() : ""))
                .setNegativeButton("Cancel", null).show();
    }

    private void applyFilterAndSort(String query) {
        filteredList.clear();
        String lower = query.trim().toLowerCase();
        for (Product p : fullList) {
            boolean matches = lower.isEmpty()
                    || (p.getName()    != null && p.getName().toLowerCase().contains(lower))
                    || (p.getBarcode() != null && p.getBarcode().toLowerCase().contains(lower))
                    || (p.getSku()     != null && p.getSku().toLowerCase().contains(lower))
                    || (p.getCategoryName() != null && p.getCategoryName().toLowerCase().contains(lower));
            if (matches) filteredList.add(p);
        }
        switch (currentSort) {
            case 1: case 2: filteredList.sort(Comparator.comparingInt(Product::getQuantity)); break;
            case 3: filteredList.sort(Comparator.comparingDouble(Product::getPrice)); break;
            case 4: filteredList.sort((a, b) -> {
                if (a.getName() == null) return 1;
                if (b.getName() == null) return -1;
                return a.getName().compareToIgnoreCase(b.getName());
            }); break;
        }
        if (emptyTv != null) {
            emptyTv.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
        }
        adapter.notifyDataSetChanged();
    }

    private void confirmDelete(Product p) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Product")
                .setMessage("Soft-delete \"" + p.getName() + "\"? (Can be restored by Admin)")
                .setPositiveButton("Delete", (d, w) -> {
                    databaseReference.child(p.getId()).child("deleted").setValue(true)
                            .addOnSuccessListener(unused -> {
                                ActivityLogger.log(this,
                                        ActivityLog.ACTION_PRODUCT_DELETED,
                                        p.getId(), p.getName(), "Soft deleted");
                                Toast.makeText(this, "Deleted: " + p.getName(),
                                        Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("Cancel", null).show();
    }

    private void exportToCsv() {
        if (fullList.isEmpty()) {
            Toast.makeText(this, "No products to export", Toast.LENGTH_SHORT).show(); return;
        }
        StringBuilder csv = new StringBuilder("Name,SKU,Barcode,Category,Quantity,Cost,Selling Price\n");
        for (Product p : fullList) {
            csv.append(csvEscape(p.getName())).append(",")
               .append(csvEscape(p.getSku())).append(",")
               .append(csvEscape(p.getBarcode())).append(",")
               .append(csvEscape(p.getCategoryName())).append(",")
               .append(p.getQuantity()).append(",")
               .append(String.format("%.2f", p.getCostPrice())).append(",")
               .append(String.format("%.2f", p.getSellingPrice())).append("\n");
        }
        try {
            File csvFile = new File(getCacheDir(), "inventory_export.csv");
            FileWriter w = new FileWriter(csvFile); w.write(csv.toString()); w.flush(); w.close();
            Uri uri = FileProvider.getUriForFile(this,
                    getPackageName() + ".fileprovider", csvFile);
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/csv");
            share.putExtra(Intent.EXTRA_STREAM, uri);
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(share, "Share CSV via…"));
        } catch (IOException e) {
            Toast.makeText(this, "Export failed: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private String csvEscape(String v) {
        if (v == null || v.isEmpty()) return "";
        if (v.contains(",") || v.contains("\"") || v.contains("\n"))
            return "\"" + v.replace("\"", "\"\"") + "\"";
        return v;
    }
}
