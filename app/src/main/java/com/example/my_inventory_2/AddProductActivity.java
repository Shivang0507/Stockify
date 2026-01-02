package com.example.my_inventory_2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;
import com.journeyapps.barcodescanner.*;

public class AddProductActivity extends AppCompatActivity {
    EditText nameEt, qtyEt, priceEt, barEt;
    Button scanBtn, addBtn;
    DatabaseReference ref;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_add_product);

        nameEt = findViewById(R.id.nameEt);
        qtyEt = findViewById(R.id.qtyEt);
        priceEt = findViewById(R.id.priceEt);
        barEt = findViewById(R.id.barEt);
        scanBtn = findViewById(R.id.scanBtn);
        addBtn = findViewById(R.id.addBtn);

        // Get current user
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String uid = user.getUid();

            // Save data under the logged-in user's node
            ref = FirebaseDatabase.getInstance(
                            "https://my-inventory-2-default-rtdb.asia-southeast1.firebasedatabase.app/")
                    .getReference("products")
                    .child(uid);  // Now using user-specific path
        } else {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        scanBtn.setOnClickListener(v -> startScanner());
        addBtn.setOnClickListener(v -> addProduct());
    }

    void startScanner() {
        ScanOptions opts = new ScanOptions();
        opts.setPrompt("Scan barcode or QR");
        opts.setBeepEnabled(true);
        opts.setOrientationLocked(true);
        barcodeLauncher.launch(opts);
    }

    ActivityResultLauncher<ScanOptions> barcodeLauncher = registerForActivityResult(
            new ScanContract(), result -> {
                if (result.getContents() != null) {
                    barEt.setText(result.getContents());
                }
            }
    );

    void addProduct() {
        String name = nameEt.getText().toString().trim();
        String qtys = qtyEt.getText().toString().trim();
        String prices = priceEt.getText().toString().trim();
        String barcode = barEt.getText().toString().trim();

        if (name.isEmpty()) { nameEt.setError("Name?"); return; }
        if (qtys.isEmpty()) { qtyEt.setError("Qty?"); return; }
        if (prices.isEmpty()) { priceEt.setError("Price?"); return; }

        int q = Integer.parseInt(qtys);
        double p = Double.parseDouble(prices);

        String id = ref.push().getKey();  // Unique ID under user
        Product pr = new Product(id, name, q, p, barcode);

        ref.child(id).setValue(pr).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Added", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Err: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
