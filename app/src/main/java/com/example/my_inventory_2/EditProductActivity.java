package com.example.my_inventory_2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

public class EditProductActivity extends AppCompatActivity {

    EditText nameEt, qtyEt, priceEt;
    Button saveBtn;
    DatabaseReference ref;
    String productId, uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_product);

        nameEt = findViewById(R.id.nameEt);
        qtyEt = findViewById(R.id.qtyEt);
        priceEt = findViewById(R.id.priceEt);
        saveBtn = findViewById(R.id.saveBtn);

        productId = getIntent().getStringExtra("productId");

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        uid = user.getUid();

        if (productId == null || productId.isEmpty()) {
            Toast.makeText(this, "Invalid product ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ref = FirebaseDatabase.getInstance("https://my-inventory-2-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("products").child(uid);

        // Load product
        ref.child(productId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Product product = snapshot.getValue(Product.class);
                if (product != null) {
                    nameEt.setText(product.getName());
                    qtyEt.setText(String.valueOf(product.getQuantity()));
                    priceEt.setText(String.valueOf(product.getPrice()));
                } else {
                    Toast.makeText(EditProductActivity.this, "Product not found", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(EditProductActivity.this, "Failed to load product", Toast.LENGTH_SHORT).show();
            }
        });

        // Save updated product
        saveBtn.setOnClickListener(v -> {
            String name = nameEt.getText().toString().trim();
            String qtyStr = qtyEt.getText().toString().trim();
            String priceStr = priceEt.getText().toString().trim();

            if (name.isEmpty()) {
                nameEt.setError("Enter name");
                return;
            }
            if (qtyStr.isEmpty()) {
                qtyEt.setError("Enter quantity");
                return;
            }
            if (priceStr.isEmpty()) {
                priceEt.setError("Enter price");
                return;
            }

            int qty = Integer.parseInt(qtyStr);
            double price = Double.parseDouble(priceStr);

            ref.child(productId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    Product existing = snapshot.getValue(Product.class);
                    if (existing != null) {
                        String barcode = existing.getBarcode();
                        Product updated = new Product(productId, name, qty, price, barcode);
                        ref.child(productId).setValue(updated)
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(EditProductActivity.this, "Product updated", Toast.LENGTH_SHORT).show();
                                    finish();
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(EditProductActivity.this, "Update failed", Toast.LENGTH_SHORT).show());
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(EditProductActivity.this, "Failed to load existing data", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}
