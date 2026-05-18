package com.example.my_inventory_2;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import android.content.Intent;
import android.widget.Toast;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.facebook.shimmer.ShimmerFrameLayout;
import java.util.ArrayList;

public class ProductsFragment extends Fragment {

    private RecyclerView rv;
    private TextView emptyTv;
    private TextInputEditText searchEt;
    private ShimmerFrameLayout shimmerFrameLayout;
    private ProductAdapter adapter;
    private ArrayList<Product> fullList = new ArrayList<>();
    private ArrayList<Product> displayList = new ArrayList<>();
    private DatabaseReference ref;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.activity_view_products, container, false);

        rv = v.findViewById(R.id.recyclerView);
        emptyTv = v.findViewById(R.id.emptyProductsTv);
        searchEt = v.findViewById(R.id.searchEt);
        shimmerFrameLayout = v.findViewById(R.id.shimmerViewContainer);
        shimmerFrameLayout.startShimmer();

        v.findViewById(R.id.toolbar).setVisibility(View.GONE); // Hide old toolbar
        v.findViewById(R.id.exportBtn).setVisibility(View.GONE);

        SessionManager sm = new SessionManager(requireContext());
        String companyId = sm.getCompanyId();
        if (companyId == null) {
            return v;
        }

        boolean canDelete = RoleManager.canDelete(requireContext());
        boolean canWrite  = RoleManager.canWrite(requireContext());

        adapter = new ProductAdapter(requireContext(), displayList, new ProductAdapter.OnProductActionListener() {
            @Override public void onEdit(Product p) {
                if (!canWrite) {
                    Toast.makeText(requireContext(), "View-only access", Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent i = new Intent(requireContext(), EditProductActivity.class);
                i.putExtra("productId", p.getId());
                startActivity(i);
            }
            @Override public void onDelete(Product p) {
                if (!canDelete) {
                    Toast.makeText(requireContext(), "Admin only", Toast.LENGTH_SHORT).show();
                    return;
                }
                confirmDelete(p);
            }
            @Override public void onStock(Product p) {
                if (!canWrite) {
                    Toast.makeText(requireContext(), "View-only access", Toast.LENGTH_SHORT).show();
                    return;
                }
                StockManager.showStockDialog(requireContext(), p, null, null);
            }
        });
        adapter.setCanDelete(canDelete);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        ref = FirebaseDatabase.getInstance().getReference("companies").child(companyId).child("products");

        ref.addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                if (!isAdded()) return;
                fullList.clear();
                for (DataSnapshot ds : snap.getChildren()) {
                    Product p = ds.getValue(Product.class);
                    if (p != null && !p.isDeleted()) {
                        p.setId(ds.getKey());
                        fullList.add(p);
                    }
                }
                filter(searchEt.getText().toString());
                
                shimmerFrameLayout.stopShimmer();
                shimmerFrameLayout.setVisibility(View.GONE);
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {
                shimmerFrameLayout.stopShimmer();
            }
        });

        searchEt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filter(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        return v;
    }

    private void filter(String q) {
        displayList.clear();
        if (q.isEmpty()) {
            displayList.addAll(fullList);
        } else {
            String lower = q.toLowerCase();
            for (Product p : fullList) {
                if ((p.getName() != null && p.getName().toLowerCase().contains(lower)) ||
                    (p.getBarcode() != null && p.getBarcode().toLowerCase().contains(lower))) {
                    displayList.add(p);
                }
            }
        }
        adapter.notifyDataSetChanged();
        emptyTv.setVisibility(displayList.isEmpty() ? View.VISIBLE : View.GONE);
        rv.setVisibility(displayList.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void confirmDelete(Product p) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Product")
                .setMessage("Soft-delete \"" + p.getName() + "\"? (Can be restored by Admin)")
                .setPositiveButton("Delete", (d, w) -> {
                    ref.child(p.getId()).child("deleted").setValue(true)
                            .addOnSuccessListener(unused -> {
                                ActivityLogger.log(requireContext(),
                                        ActivityLog.ACTION_PRODUCT_DELETED,
                                        p.getId(), p.getName(), "Soft deleted");
                                Toast.makeText(requireContext(), "Deleted: " + p.getName(),
                                        Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("Cancel", null).show();
    }
}
