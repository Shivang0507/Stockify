package com.example.my_inventory_2;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import com.google.firebase.storage.*;

public class EditProductActivity extends AppCompatActivity {

    TextInputEditText nameEt, qtyEt, priceEt, costPriceEt, skuEt, expiryEt;
    TextInputLayout   expiryInputLayout;
    MaterialButton saveBtn;
    ImageView productImageView;
    TextView imagePickerHint;
    View imageCard;

    DatabaseReference ref;
    StorageReference storageRef;
    String productId, uid, companyId;

    String cachedBarcode  = "";
    String cachedImageUrl = null;
    String cachedCatId    = null, cachedCatName = null;
    String cachedSupId    = null, cachedSupName = null;
    String cachedSku      = "";
    String cachedExpiry   = "";
    double cachedCostPrice = 0;
    long   cachedCreatedAt = 0;
    String cachedCreatedBy = null;
    Uri    newImageUri     = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_product);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        nameEt           = findViewById(R.id.nameEt);
        qtyEt            = findViewById(R.id.qtyEt);
        priceEt          = findViewById(R.id.priceEt);
        costPriceEt      = findViewById(R.id.costPriceEt);
        skuEt            = findViewById(R.id.skuEt);
        expiryEt         = findViewById(R.id.expiryEt);
        expiryInputLayout = findViewById(R.id.expiryInputLayout);
        saveBtn          = findViewById(R.id.saveBtn);
        productImageView = findViewById(R.id.productImageView);
        imagePickerHint  = findViewById(R.id.imagePickerHint);
        imageCard        = findViewById(R.id.imageCard);

        productId = getIntent().getStringExtra("productId");

        if (FirebaseAuth.getInstance().getCurrentUser() == null) { finish(); return; }
        SessionManager sm = new SessionManager(this);
        uid       = sm.getUid();
        companyId = sm.getCompanyId();
        if (companyId == null || productId == null || productId.isEmpty()) { finish(); return; }

        ref = FirebaseDatabase.getInstance()
                .getReference("companies").child(companyId).child("products");
        storageRef = FirebaseStorage.getInstance()
                .getReference("product_images").child(companyId);

        // Native DatePickerDialog setup for Expiry Date
        expiryEt.setOnClickListener(v -> {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            int year = cal.get(java.util.Calendar.YEAR);
            int month = cal.get(java.util.Calendar.MONTH);
            int day = cal.get(java.util.Calendar.DAY_OF_MONTH);

            android.app.DatePickerDialog dpd = new android.app.DatePickerDialog(
                    EditProductActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String dateStr = String.format(java.util.Locale.US, "%04d-%02d-%02d",
                                selectedYear, selectedMonth + 1, selectedDay);
                        expiryEt.setText(dateStr);
                    },
                    year, month, day
            );
            dpd.show();
        });

        loadProduct();
        imageCard.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));
        saveBtn.setOnClickListener(v -> saveProduct());
    }

    private final ActivityResultLauncher<String> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    newImageUri = uri;
                    productImageView.setVisibility(View.VISIBLE);
                    imagePickerHint.setVisibility(View.GONE);
                    Glide.with(this).load(uri).centerCrop().into(productImageView);
                }
            });

    private void loadProduct() {
        ref.child(productId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Product product = snapshot.getValue(Product.class);
                if (product != null) {
                    nameEt.setText(product.getName());
                    qtyEt.setText(String.valueOf(product.getQuantity()));
                    priceEt.setText(String.valueOf(product.getSellingPrice()));

                    cachedBarcode    = product.getBarcode()  != null ? product.getBarcode()  : "";
                    cachedImageUrl   = product.getImageUrl() != null ? product.getImageUrl() : null;
                    cachedCatId      = product.getCategoryId();
                    cachedCatName    = product.getCategoryName();
                    cachedSupId      = product.getSupplierId();
                    cachedSupName    = product.getSupplierName();
                    cachedSku        = product.getSku()        != null ? product.getSku()        : "";
                    cachedExpiry     = product.getExpiryDate() != null ? product.getExpiryDate() : "";
                    cachedCostPrice  = product.getCostPrice();
                    cachedCreatedAt  = product.getCreatedAt();
                    cachedCreatedBy  = product.getCreatedBy();

                    if (skuEt != null)       skuEt.setText(cachedSku);
                    if (expiryEt != null)    expiryEt.setText(cachedExpiry);
                    if (costPriceEt != null) costPriceEt.setText(String.valueOf(cachedCostPrice));

                    // Show Expiry Date field only if category is 'Food' or 'food'
                    if (cachedCatName != null && cachedCatName.equalsIgnoreCase("Food")) {
                        expiryInputLayout.setVisibility(View.VISIBLE);
                    } else {
                        expiryInputLayout.setVisibility(View.GONE);
                    }

                    if (cachedImageUrl != null && !cachedImageUrl.isEmpty()) {
                        productImageView.setVisibility(View.VISIBLE);
                        imagePickerHint.setVisibility(View.GONE);
                        Glide.with(EditProductActivity.this)
                                .load(cachedImageUrl).centerCrop().into(productImageView);
                    }
                } else {
                    Toast.makeText(EditProductActivity.this,
                            "Product not found", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(EditProductActivity.this,
                        "Failed to load product", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveProduct() {
        String name     = nameEt.getText().toString().trim();
        String qtyStr   = qtyEt.getText().toString().trim();
        String priceStr = priceEt.getText().toString().trim();

        if (name.isEmpty())     { nameEt.setError("Enter name"); return; }
        if (qtyStr.isEmpty())   { qtyEt.setError("Enter quantity"); return; }
        if (priceStr.isEmpty()) { priceEt.setError("Enter price"); return; }

        int qty; double sellingPrice;
        try { qty          = Integer.parseInt(qtyStr); }
        catch (NumberFormatException e) { qtyEt.setError("Invalid number"); return; }
        try { sellingPrice = Double.parseDouble(priceStr); }
        catch (NumberFormatException e) { priceEt.setError("Invalid price"); return; }

        double costPrice = cachedCostPrice;
        if (costPriceEt != null && costPriceEt.getText() != null
                && !costPriceEt.getText().toString().trim().isEmpty()) {
            try { costPrice = Double.parseDouble(costPriceEt.getText().toString().trim()); }
            catch (NumberFormatException e) { costPrice = cachedCostPrice; }
        }

        String sku    = (skuEt    != null && skuEt.getText()    != null) ? skuEt.getText().toString().trim()    : cachedSku;
        String expiry = (expiryEt != null && expiryEt.getText() != null) ? expiryEt.getText().toString().trim() : cachedExpiry;

        saveBtn.setEnabled(false);

        final double finalCost = costPrice;
        final String finalSku  = sku;
        final String finalExp  = expiry;

        if (newImageUri != null) {
            StorageReference imageRef = storageRef.child(productId + ".jpg");
            imageRef.putFile(newImageUri)
                    .addOnSuccessListener(snap ->
                            imageRef.getDownloadUrl().addOnSuccessListener(downloadUri ->
                                    writeProduct(name, qty, sellingPrice, finalCost,
                                            downloadUri.toString(), finalSku, finalExp)))
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Image upload failed", Toast.LENGTH_SHORT).show();
                        writeProduct(name, qty, sellingPrice, finalCost,
                                cachedImageUrl, finalSku, finalExp);
                    });
        } else {
            writeProduct(name, qty, sellingPrice, finalCost, cachedImageUrl, finalSku, finalExp);
        }
    }

    private void writeProduct(String name, int qty, double sellingPrice, double costPrice,
                              String imageUrl, String sku, String expiry) {
        Product updated = new Product(productId, name, qty, sellingPrice,
                cachedBarcode, imageUrl, cachedCatId, cachedCatName, cachedSupId, cachedSupName);
        updated.setSku(sku);
        updated.setCostPrice(costPrice);
        updated.setSellingPrice(sellingPrice);
        updated.setExpiryDate(expiry);
        updated.setCreatedBy(cachedCreatedBy);
        updated.setCreatedAt(cachedCreatedAt);
        updated.setUpdatedBy(uid);
        updated.setUpdatedAt(System.currentTimeMillis());

        ref.child(productId).setValue(updated)
                .addOnSuccessListener(unused -> {
                    ActivityLogger.log(this, ActivityLog.ACTION_PRODUCT_UPDATED,
                            productId, name, "Updated");
                    Toast.makeText(this, "Product updated!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    saveBtn.setEnabled(true);
                    Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
                });
    }
}
