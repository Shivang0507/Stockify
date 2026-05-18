package com.example.my_inventory_2;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import com.facebook.shimmer.ShimmerFrameLayout;

import java.util.ArrayList;
import java.util.Collections;

public class SalesFragment extends Fragment {

    private RecyclerView rv;
    private TextView emptyTv;
    private ShimmerFrameLayout shimmerFrameLayout;
    private SaleAdapter adapter;
    private ArrayList<Sale> list = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.activity_sales_history, container, false);

        v.findViewById(R.id.toolbar).setVisibility(View.GONE);

        rv = v.findViewById(R.id.salesRecyclerView);
        emptyTv = v.findViewById(R.id.emptySalesTv);
        shimmerFrameLayout = v.findViewById(R.id.shimmerViewContainerSales);
        shimmerFrameLayout.startShimmer();

        SessionManager sm = new SessionManager(requireContext());
        String companyId = sm.getCompanyId();
        if (companyId == null) {
            return v;
        }

        adapter = new SaleAdapter(requireContext(), list, sale -> {
            ReceiptGenerator.generate(requireContext(), sale, sm.getCompanyName());
        });
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("companies").child(companyId).child("sales");

        ref.orderByChild("createdAt").addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                if (!isAdded()) return;
                list.clear();
                for (DataSnapshot ds : snap.getChildren()) {
                    Sale s = ds.getValue(Sale.class);
                    if (s != null) { s.setSaleId(ds.getKey()); list.add(s); }
                }
                Collections.reverse(list);
                adapter.notifyDataSetChanged();
                shimmerFrameLayout.stopShimmer();
                shimmerFrameLayout.setVisibility(View.GONE);
                emptyTv.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                rv.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {
                shimmerFrameLayout.stopShimmer();
            }
        });

        return v;
    }
}
