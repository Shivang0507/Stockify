package com.example.my_inventory_2;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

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
import com.journeyapps.barcodescanner.*;

import java.util.ArrayList;

public class AddProductActivity extends AppCompatActivity {

    TextInputEditText nameEt, qtyEt, priceEt, barEt, skuEt, costPriceEt, expiryEt;
    TextInputLayout   expiryInputLayout;
    MaterialButton    scanBtn, addBtn;
    ImageView         productImageView;
    TextView          imagePickerHint;
    View              imageCard;
    Spinner           categorySpinner, supplierSpinner;

    DatabaseReference ref, catRef, supRef;
    StorageReference  storageRef;
    String companyId, uid;
    Uri selectedImageUri = null;

    ArrayList<Category> categoryList  = new ArrayList<>();
    ArrayList<String>   categoryNames = new ArrayList<>();
    ArrayList<Supplier> supplierList  = new ArrayList<>();
    ArrayList<String>   supplierNames = new ArrayList<>();
    ArrayAdapter<String> catAdapter, supAdapter;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_add_product);

        Toolbar tb = findViewById(R.id.toolbar);
        tb.setNavigationOnClickListener(v -> finish());

        nameEt           = findViewById(R.id.nameEt);
        qtyEt            = findViewById(R.id.qtyEt);
        priceEt          = findViewById(R.id.priceEt);
        barEt            = findViewById(R.id.barEt);
        skuEt            = findViewById(R.id.skuEt);
        costPriceEt      = findViewById(R.id.costPriceEt);
        expiryEt         = findViewById(R.id.expiryEt);
        expiryInputLayout = findViewById(R.id.expiryInputLayout);
        scanBtn          = findViewById(R.id.scanBtn);
        addBtn           = findViewById(R.id.addBtn);
        productImageView = findViewById(R.id.productImageView);
        imagePickerHint  = findViewById(R.id.imagePickerHint);
        imageCard        = findViewById(R.id.imageCard);
        categorySpinner  = findViewById(R.id.categorySpinner);
        supplierSpinner  = findViewById(R.id.supplierSpinner);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) { finish(); return; }
        SessionManager sm = new SessionManager(this);
        companyId = sm.getCompanyId();
        uid       = sm.getUid();
        if (companyId == null) { finish(); return; }

        ref        = FirebaseDatabase.getInstance().getReference("companies").child(companyId).child("products");
        catRef     = FirebaseDatabase.getInstance().getReference("companies").child(companyId).child("categories");
        supRef     = FirebaseDatabase.getInstance().getReference("companies").child(companyId).child("suppliers");
        storageRef = FirebaseStorage.getInstance().getReference("product_images").child(companyId);

        // Category spinner
        categoryNames.add("No Category");
        categoryList.add(null);
        catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryNames);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(catAdapter);
        catRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                for (DataSnapshot ds : snap.getChildren()) {
                    Category c = ds.getValue(Category.class);
                    if (c != null) { c.setId(ds.getKey()); categoryList.add(c); categoryNames.add(c.getName()); }
                }
                catAdapter.notifyDataSetChanged();
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {}
        });

        // Supplier spinner
        supplierNames.add("No Supplier");
        supplierList.add(null);
        supAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, supplierNames);
        supAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        supplierSpinner.setAdapter(supAdapter);
        supRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                for (DataSnapshot ds : snap.getChildren()) {
                    Supplier su = ds.getValue(Supplier.class);
                    if (su != null) { su.setId(ds.getKey()); supplierList.add(su); supplierNames.add(su.getName()); }
                }
                supAdapter.notifyDataSetChanged();
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {}
        });

        // Dynamic Category-based Expiry Date visibility and DatePicker setup
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCategoryName = categoryNames.get(position);
                if (selectedCategoryName != null && selectedCategoryName.equalsIgnoreCase("Food")) {
                    expiryInputLayout.setVisibility(View.VISIBLE);
                } else {
                    expiryInputLayout.setVisibility(View.GONE);
                    expiryEt.setText(""); // Reset date if category changes away from Food
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {
                expiryInputLayout.setVisibility(View.GONE);
            }
        });

        expiryEt.setOnClickListener(v -> {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            int year = cal.get(java.util.Calendar.YEAR);
            int month = cal.get(java.util.Calendar.MONTH);
            int day = cal.get(java.util.Calendar.DAY_OF_MONTH);

            android.app.DatePickerDialog dpd = new android.app.DatePickerDialog(
                    AddProductActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String dateStr = String.format(java.util.Locale.US, "%04d-%02d-%02d",
                                selectedYear, selectedMonth + 1, selectedDay);
                        expiryEt.setText(dateStr);
                    },
                    year, month, day
            );
            dpd.show();
        });

        imageCard.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));
        scanBtn.setOnClickListener(v -> barcodeLauncher.launch(new ScanOptions().setBeepEnabled(true)));
        addBtn.setOnClickListener(v -> addProduct());
    }

    private final ActivityResultLauncher<String> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    productImageView.setVisibility(View.VISIBLE);
                    imagePickerHint.setVisibility(View.GONE);
                    Glide.with(this).load(uri).centerCrop().into(productImageView);
                }
            });

    private final ActivityResultLauncher<ScanOptions> barcodeLauncher =
            registerForActivityResult(new ScanContract(), result -> {
                if (result.getContents() != null) barEt.setText(result.getContents());
            });

    private void addProduct() {
        String name     = nameEt.getText().toString().trim();
        String qtyStr   = qtyEt.getText().toString().trim();
        String priceStr = priceEt.getText().toString().trim();
        String barcode  = barEt.getText() != null ? barEt.getText().toString().trim() : "";
        String sku      = skuEt != null && skuEt.getText() != null ? skuEt.getText().toString().trim() : "";
        String expiry   = expiryEt != null && expiryEt.getText() != null ? expiryEt.getText().toString().trim() : "";

        if (name.isEmpty())    { nameEt.setError("Required"); return; }
        if (qtyStr.isEmpty())  { qtyEt.setError("Required"); return; }
        if (priceStr.isEmpty()){ priceEt.setError("Required"); return; }

        int qty; double sellingPrice, costPrice = 0;
        try { qty = Integer.parseInt(qtyStr); } catch (NumberFormatException e) { qtyEt.setError("Invalid"); return; }
        try { sellingPrice = Double.parseDouble(priceStr); } catch (NumberFormatException e) { priceEt.setError("Invalid"); return; }
        if (costPriceEt != null && costPriceEt.getText() != null && !costPriceEt.getText().toString().trim().isEmpty()) {
            try { costPrice = Double.parseDouble(costPriceEt.getText().toString().trim()); }
            catch (NumberFormatException e) { costPrice = 0; }
        }

        int catPos = categorySpinner.getSelectedItemPosition();
        int supPos = supplierSpinner.getSelectedItemPosition();
        Category selectedCat = (catPos < categoryList.size()) ? categoryList.get(catPos) : null;
        Supplier selectedSup = (supPos < supplierList.size()) ? supplierList.get(supPos) : null;

        addBtn.setEnabled(false);
        String productId = ref.push().getKey();
        if (productId == null) { addBtn.setEnabled(true); return; }

        final double finalCost   = costPrice;
        final double finalSell   = sellingPrice;
        final String finalSku    = sku;
        final String finalExpiry = expiry;
        final String finalBar    = barcode;
        final String catId   = selectedCat != null ? selectedCat.getId()   : null;
        final String catName = selectedCat != null ? selectedCat.getName() : null;
        final String supId   = selectedSup != null ? selectedSup.getId()   : null;
        final String supName = selectedSup != null ? selectedSup.getName() : null;

        if (selectedImageUri != null) {
            StorageReference imgRef = storageRef.child(productId + ".jpg");
            imgRef.putFile(selectedImageUri)
                    .addOnSuccessListener(t -> imgRef.getDownloadUrl().addOnSuccessListener(url ->
                            saveProduct(productId, name, qty, finalSell, finalCost,
                                    finalBar, url.toString(), catId, catName, supId, supName,
                                    finalSku, finalExpiry)))
                    .addOnFailureListener(e -> saveProduct(productId, name, qty, finalSell, finalCost,
                            finalBar, null, catId, catName, supId, supName, finalSku, finalExpiry));
        } else {
            saveProduct(productId, name, qty, finalSell, finalCost,
                    finalBar, null, catId, catName, supId, supName, finalSku, finalExpiry);
        }
    }

    private void saveProduct(String id, String name, int qty,
                             double sellingPrice, double costPrice,
                             String barcode, String imageUrl,
                             String catId, String catName,
                             String supId, String supName,
                             String sku, String expiry) {
        Product p = new Product(id, name, qty, sellingPrice, barcode, imageUrl,
                catId, catName, supId, supName);
        p.setSku(sku);
        p.setCostPrice(costPrice);
        p.setSellingPrice(sellingPrice);
        p.setExpiryDate(expiry);
        p.setCreatedBy(uid);
        p.setCreatedAt(System.currentTimeMillis());

        ref.child(id).setValue(p).addOnCompleteListener(task -> {
            addBtn.setEnabled(true);
            if (task.isSuccessful()) {
                ActivityLogger.log(this, ActivityLog.ACTION_PRODUCT_ADDED, id, name,
                        "Qty: " + qty + " | Sell: " + sellingPrice + " | Cost: " + costPrice);
                Toast.makeText(this, "Product added!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                String err = task.getException() != null ? task.getException().getMessage() : "Unknown";
                Toast.makeText(this, "Error: " + err, Toast.LENGTH_LONG).show();
            }
        });
    }
}
