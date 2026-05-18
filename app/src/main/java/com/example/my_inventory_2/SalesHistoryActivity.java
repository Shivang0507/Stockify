package com.example.my_inventory_2;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;

public class SalesHistoryActivity extends AppCompatActivity {

    private RecyclerView rv;
    private TextView emptyTv;
    private SaleAdapter adapter;
    private ArrayList<Sale> list = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales_history);

        Toolbar tb = findViewById(R.id.toolbar);
        tb.setNavigationOnClickListener(v -> finish());

        rv      = findViewById(R.id.salesRecyclerView);
        emptyTv = findViewById(R.id.emptySalesTv);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) { finish(); return; }
        SessionManager sm = new SessionManager(this);
        String companyId = sm.getCompanyId();
        if (companyId == null) { finish(); return; }

        adapter = new SaleAdapter(this, list, sale -> {
            ReceiptGenerator.generate(this, sale, sm.getCompanyName());
        });
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("companies").child(companyId).child("sales");

        ref.orderByChild("createdAt").addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                list.clear();
                for (DataSnapshot ds : snap.getChildren()) {
                    Sale s = ds.getValue(Sale.class);
                    if (s != null) { s.setSaleId(ds.getKey()); list.add(s); }
                }
                Collections.reverse(list); // Newest first
                adapter.notifyDataSetChanged();
                emptyTv.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                rv.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {}
        });
    }
}
