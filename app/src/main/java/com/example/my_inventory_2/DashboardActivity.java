package com.example.my_inventory_2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private TextView totalTv, lowTv;
    private Button viewBtn, addBtn, logoutBtn;
    private RecyclerView lowStockRecyclerView;
    private ProductAdapter adapter;
    private List<Product> lowStockList = new ArrayList<>();
    private DatabaseReference ref;

    private static final int LOW_THRESHOLD = 5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        totalTv = findViewById(R.id.totalItemsTv);
        lowTv = findViewById(R.id.lowStockCountTv);
        viewBtn = findViewById(R.id.viewProductsBtn);
        addBtn = findViewById(R.id.addProductBtn);
        logoutBtn = findViewById(R.id.logoutBtn);
        lowStockRecyclerView = findViewById(R.id.lowStockRecyclerView);

        lowStockRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(this, lowStockList, new ProductAdapter.OnProductActionListener() {

            @Override
            public void onEdit(Product product) {
                Intent intent = new Intent(DashboardActivity.this, EditProductActivity.class);
                intent.putExtra("productId", product.getId()); // Send the product ID
                startActivity(intent);
            }


            @Override
            public void onDelete(Product product) {
                ref.child(product.getId()).removeValue().addOnSuccessListener(unused -> {
                    Toast.makeText(DashboardActivity.this, "Deleted: " + product.getName(), Toast.LENGTH_SHORT).show();
                });
            }
        });
        lowStockRecyclerView.setAdapter(adapter);

        // ✅ Filter data per user
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            redirectToLogin();
            return;
        }

        String uid = user.getUid();
        ref = FirebaseDatabase.getInstance("https://my-inventory-2-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("products")
                .child(uid);  // ✅ user-specific path

        loadStats();

        viewBtn.setOnClickListener(v -> {
            if (isUserLoggedIn()) {
                startActivity(new Intent(DashboardActivity.this, ViewProductsActivity.class));
            } else {
                redirectToLogin();
            }
        });

        addBtn.setOnClickListener(v -> {
            if (isUserLoggedIn()) {
                startActivity(new Intent(DashboardActivity.this, AddProductActivity.class));
            } else {
                redirectToLogin();
            }
        });

        logoutBtn.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            redirectToLogin();
            finish();
        });
    }

    private void loadStats() {
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                int total = 0, low = 0;
                lowStockList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Product p = ds.getValue(Product.class);
                    if (p != null) {
                        total++;
                        if (p.getQuantity() <= LOW_THRESHOLD) {
                            low++;
                            lowStockList.add(p);
                        }
                    }
                }
                totalTv.setText("Total Items: " + total);
                lowTv.setText("Low Stock Items: " + low);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(DashboardActivity.this, "Failed to load data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean isUserLoggedIn() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user != null;
    }

    private void redirectToLogin() {
        Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(DashboardActivity.this, LoginActivity.class));
        finish();
    }
}
