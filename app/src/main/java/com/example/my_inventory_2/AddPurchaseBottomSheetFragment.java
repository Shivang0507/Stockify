package com.example.my_inventory_2;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class AddPurchaseBottomSheetFragment extends BottomSheetDialogFragment {

    private Spinner supplierSpinner, productSpinner;
    private TextInputEditText qtyEt, costPriceEt;
    private TextView totalCostTv;
    private MaterialButton cancelBtn, saveBtn;

    private ArrayList<Supplier> supplierList = new ArrayList<>();
    private ArrayList<Product> productList = new ArrayList<>();
    private String companyId;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_purchase, container, false);

        supplierSpinner = view.findViewById(R.id.supplierSpinner);
        productSpinner = view.findViewById(R.id.productSpinner);
        qtyEt = view.findViewById(R.id.qtyEt);
        costPriceEt = view.findViewById(R.id.costPriceEt);
        totalCostTv = view.findViewById(R.id.totalCostTv);
        cancelBtn = view.findViewById(R.id.cancelBtn);
        saveBtn = view.findViewById(R.id.saveBtn);

        sessionManager = new SessionManager(requireContext());
        companyId = sessionManager.getCompanyId();

        loadSuppliers();
        loadProducts();

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { updateTotal(); }
        };
        qtyEt.addTextChangedListener(watcher);
        costPriceEt.addTextChangedListener(watcher);

        cancelBtn.setOnClickListener(v -> dismiss());
        saveBtn.setOnClickListener(v -> savePurchase());

        return view;
    }

    private void loadSuppliers() {
        FirebaseDatabase.getInstance().getReference("companies").child(companyId).child("suppliers")
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override public void onDataChange(@NonNull DataSnapshot snap) {
                    supplierList.clear();
                    ArrayList<String> names = new ArrayList<>();
                    for (DataSnapshot ds : snap.getChildren()) {
                        Supplier s = ds.getValue(Supplier.class);
                        if (s != null) {
                            s.setId(ds.getKey());
                            supplierList.add(s);
                            names.add(s.getName());
                        }
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, names);
                    supplierSpinner.setAdapter(adapter);
                }
                @Override public void onCancelled(@NonNull DatabaseError e) {}
            });
    }

    private void loadProducts() {
        FirebaseDatabase.getInstance().getReference("companies").child(companyId).child("products")
            .orderByChild("isDeleted").equalTo(false)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override public void onDataChange(@NonNull DataSnapshot snap) {
                    productList.clear();
                    ArrayList<String> names = new ArrayList<>();
                    for (DataSnapshot ds : snap.getChildren()) {
                        Product p = ds.getValue(Product.class);
                        if (p != null && !p.isDeleted()) {
                            p.setId(ds.getKey());
                            productList.add(p);
                            names.add(p.getName());
                        }
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, names);
                    productSpinner.setAdapter(adapter);
                }
                @Override public void onCancelled(@NonNull DatabaseError e) {}
            });
    }

    private void updateTotal() {
        String qtyStr = qtyEt.getText().toString();
        String costStr = costPriceEt.getText().toString();
        try {
            int q = qtyStr.isEmpty() ? 0 : Integer.parseInt(qtyStr);
            double c = costStr.isEmpty() ? 0.0 : Double.parseDouble(costStr);
            totalCostTv.setText(String.format("Total Cost: ₹%.2f", q * c));
        } catch (Exception e) {
            totalCostTv.setText("Total Cost: ₹0.00");
        }
    }

    private void savePurchase() {
        if (!RoleManager.canWrite(requireContext())) {
            Toast.makeText(requireContext(), "You do not have permission to purchase", Toast.LENGTH_SHORT).show();
            return;
        }

        int sIdx = supplierSpinner.getSelectedItemPosition();
        int pIdx = productSpinner.getSelectedItemPosition();
        String qtyStr = qtyEt.getText().toString();
        String costStr = costPriceEt.getText().toString();

        if (sIdx == -1 || pIdx == -1 || qtyStr.isEmpty() || costStr.isEmpty()) {
            Toast.makeText(requireContext(), "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Supplier supplier = supplierList.get(sIdx);
        Product product = productList.get(pIdx);
        int qty = Integer.parseInt(qtyStr);
        double cost = Double.parseDouble(costStr);
        double total = qty * cost;

        saveBtn.setEnabled(false);

        Purchase purchase = new Purchase(
                supplier.getId(),
                supplier.getName(),
                product.getId(),
                product.getName(),
                qty, cost, total,
                sessionManager.getName(),
                System.currentTimeMillis()
        );

        DatabaseReference compRef = FirebaseDatabase.getInstance().getReference("companies").child(companyId);
        String purchaseId = compRef.child("purchases").push().getKey();
        compRef.child("purchases").child(purchaseId).setValue(purchase)
            .addOnSuccessListener(aVoid -> {
                // Now perform atomic stock IN via InventoryMovementManager
                InventoryMovementManager.perform(requireContext(), product, "IN", qty, null, 
                        "Purchase from " + supplier.getName() + " (Cost: ₹" + cost + ")", null);
                
                // Update product costPrice in DB
                compRef.child("products").child(product.getId()).child("costPrice").setValue(cost);
                
                Toast.makeText(requireContext(), "Purchase saved & stock updated", Toast.LENGTH_SHORT).show();
                dismiss();
            })
            .addOnFailureListener(e -> {
                Toast.makeText(requireContext(), "Failed to save purchase", Toast.LENGTH_SHORT).show();
                saveBtn.setEnabled(true);
            });
    }
}
