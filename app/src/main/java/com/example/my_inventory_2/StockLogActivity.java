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
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.Collections;

public class StockLogActivity extends AppCompatActivity {

    RecyclerView rv;
    TextView emptyTv;
    StockLogAdapter adapter;
    ArrayList<StockLog> list = new ArrayList<>();

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_stock_log);

        Toolbar tb = findViewById(R.id.toolbar);
        tb.setNavigationOnClickListener(v -> finish());

        rv      = findViewById(R.id.stockLogRecyclerView);
        emptyTv = findViewById(R.id.emptyStockLogTv);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) { finish(); return; }
        SessionManager sm = new SessionManager(this);
        String companyId = sm.getCompanyId();
        if (companyId == null) { finish(); return; }

        adapter = new StockLogAdapter(this, list);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("companies").child(companyId).child("stock_logs");

        ref.orderByChild("timestamp").addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                list.clear();
                for (DataSnapshot ds : snap.getChildren()) {
                    StockLog log = ds.getValue(StockLog.class);
                    if (log != null) { log.setId(ds.getKey()); list.add(log); }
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
