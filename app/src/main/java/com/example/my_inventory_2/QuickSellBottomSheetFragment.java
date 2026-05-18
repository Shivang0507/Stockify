package com.example.my_inventory_2;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class QuickSellBottomSheetFragment extends BottomSheetDialogFragment {

    private static final String ARG_PRODUCT_ID = "product_id";
    private static final String ARG_BARCODE    = "barcode";

    private Product currentProduct;
    private int currentQty = 1;

    // UI
    private ImageView    productImageIv;
    private TextView     productNameTv, productStockTv, productPriceTv, totalPriceTv, skuTv;
    private TextInputEditText qtyEt;
    private MaterialButton qtyDecrBtn, qtyIncrBtn, confirmBtn, cancelBtn;
    private ChipGroup    paymentMethodGroup;

    public static QuickSellBottomSheetFragment forProduct(String productId) {
        QuickSellBottomSheetFragment f = new QuickSellBottomSheetFragment();
        Bundle b = new Bundle();
        b.putString(ARG_PRODUCT_ID, productId);
        f.setArguments(b);
        return f;
    }

    public static QuickSellBottomSheetFragment forBarcode(String barcode) {
        QuickSellBottomSheetFragment f = new QuickSellBottomSheetFragment();
        Bundle b = new Bundle();
        b.putString(ARG_BARCODE, barcode);
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_quick_sell_bottom_sheet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        productImageIv       = view.findViewById(R.id.productImageIv);
        productNameTv        = view.findViewById(R.id.productNameTv);
        productStockTv       = view.findViewById(R.id.productStockTv);
        productPriceTv       = view.findViewById(R.id.productPriceTv);
        skuTv                = view.findViewById(R.id.productSkuTv);
        totalPriceTv         = view.findViewById(R.id.totalPriceTv);
        qtyEt                = view.findViewById(R.id.qtyEt);
        qtyDecrBtn           = view.findViewById(R.id.qtyDecrBtn);
        qtyIncrBtn           = view.findViewById(R.id.qtyIncrBtn);
        confirmBtn           = view.findViewById(R.id.confirmBtn);
        cancelBtn            = view.findViewById(R.id.cancelBtn);
        paymentMethodGroup   = view.findViewById(R.id.paymentMethodGroup);

        qtyEt.setText("1");

        qtyDecrBtn.setOnClickListener(v -> {
            if (currentQty > 1) { currentQty--; qtyEt.setText(String.valueOf(currentQty)); updateTotal(); }
        });
        qtyIncrBtn.setOnClickListener(v -> {
            currentQty++; qtyEt.setText(String.valueOf(currentQty)); updateTotal();
        });
        qtyEt.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                try { currentQty = Integer.parseInt(s.toString()); } catch (NumberFormatException e) { currentQty = 1; }
                updateTotal();
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        cancelBtn.setOnClickListener(v -> dismiss());
        confirmBtn.setOnClickListener(v -> confirm());

        if (getArguments() != null) {
            String productId = getArguments().getString(ARG_PRODUCT_ID);
            String barcode   = getArguments().getString(ARG_BARCODE);
            if (productId != null) loadProductById(productId);
            else if (barcode != null) loadProductByBarcode(barcode);
        }
    }

    private void loadProductById(String productId) {
        SessionManager sm = new SessionManager(requireContext());
        String companyId = sm.getCompanyId();
        if (companyId == null) return;

        FirebaseDatabase.getInstance()
                .getReference("companies").child(companyId).child("products").child(productId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override public void onDataChange(@NonNull DataSnapshot snap) {
                        Product p = snap.getValue(Product.class);
                        if (p != null) { p.setId(snap.getKey()); bindProduct(p); }
                        else Toast.makeText(requireContext(), "Product not found", Toast.LENGTH_SHORT).show();
                    }
                    @Override public void onCancelled(@NonNull DatabaseError e) {}
                });
    }

    private void loadProductByBarcode(String barcode) {
        SessionManager sm = new SessionManager(requireContext());
        String companyId = sm.getCompanyId();
        if (companyId == null) return;

        String barcodeLC = barcode.toLowerCase();
        FirebaseDatabase.getInstance()
                .getReference("companies").child(companyId).child("products")
                .orderByChild("barcodeLowercase").equalTo(barcodeLC)
                .limitToFirst(1)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override public void onDataChange(@NonNull DataSnapshot snap) {
                        if (snap.exists()) {
                            for (DataSnapshot ds : snap.getChildren()) {
                                Product p = ds.getValue(Product.class);
                                if (p != null) { p.setId(ds.getKey()); bindProduct(p); }
                            }
                        } else {
                            Toast.makeText(requireContext(), "No product found for barcode: " + barcode, Toast.LENGTH_LONG).show();
                            dismiss();
                        }
                    }
                    @Override public void onCancelled(@NonNull DatabaseError e) {}
                });
    }

    private void bindProduct(Product p) {
        currentProduct = p;
        productNameTv.setText(p.getName());
        productStockTv.setText("Stock: " + p.getQuantity());
        productPriceTv.setText(String.format("Price: ₹%.2f", p.getSellingPrice()));

        if (p.getSku() != null && !p.getSku().isEmpty()) {
            skuTv.setVisibility(View.VISIBLE);
            skuTv.setText("SKU: " + p.getSku());
        } else {
            skuTv.setVisibility(View.GONE);
        }

        if (p.getImageUrl() != null && !p.getImageUrl().isEmpty()) {
            Glide.with(this).load(p.getImageUrl()).centerCrop().into(productImageIv);
        }
        updateTotal();
    }

    private void updateTotal() {
        if (currentProduct == null) return;
        double total = currentProduct.getSellingPrice() * currentQty;
        totalPriceTv.setText(String.format("Total: ₹%.2f", total));
    }

    private void confirm() {
        if (currentProduct == null) {
            Toast.makeText(requireContext(), "No product loaded", Toast.LENGTH_SHORT).show();
            return;
        }
        if (currentQty <= 0) {
            Toast.makeText(requireContext(), "Quantity must be > 0", Toast.LENGTH_SHORT).show();
            return;
        }
        if (currentQty > currentProduct.getQuantity()) {
            Toast.makeText(requireContext(), "Insufficient stock available (Available: " + currentProduct.getQuantity() + ")", Toast.LENGTH_LONG).show();
            return;
        }

        String paymentMethod = "CASH";
        int pmChecked = paymentMethodGroup.getCheckedChipId();
        if (pmChecked == R.id.chipCard)    paymentMethod = "CARD";
        else if (pmChecked == R.id.chipUpi) paymentMethod = "UPI";

        confirmBtn.setEnabled(false);
        final String finalPayment = paymentMethod;

        InventoryMovementManager.perform(requireContext(), currentProduct,
                InventoryMovementManager.TYPE_SALE, currentQty, finalPayment, "Quick Sell POS",
                new InventoryMovementManager.Callback() {
                    @Override public void onSuccess(String message, Sale sale) {
                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                        dismiss();
                    }
                    @Override public void onError(String errorMessage) {
                        confirmBtn.setEnabled(true);
                        Toast.makeText(requireContext(), "Error: " + errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
    }
}
