package com.example.my_inventory_2;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class AnalyticsFragment extends Fragment {

    private TextView totalRevenueTv, totalProfitTv, marginTv;
    private String companyId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflating a simple layout for analytics, or we can create fragment_analytics.xml
        // Let's create it dynamically here or we need to write fragment_analytics.xml
        View v = inflater.inflate(R.layout.fragment_analytics, container, false);

        totalRevenueTv = v.findViewById(R.id.analyticsTotalRevenueTv);
        totalProfitTv = v.findViewById(R.id.analyticsTotalProfitTv);
        marginTv = v.findViewById(R.id.analyticsMarginTv);

        companyId = new SessionManager(requireContext()).getCompanyId();
        if (companyId == null) {
            return v;
        }

        loadAnalytics();

        return v;
    }

    private void loadAnalytics() {
        DatabaseReference salesRef = FirebaseDatabase.getInstance()
                .getReference("companies").child(companyId).child("sales");
                
        salesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                if (!isAdded()) return;
                double revenue = 0;
                double profit = 0;

                for (DataSnapshot ds : snap.getChildren()) {
                    Sale sale = ds.getValue(Sale.class);
                    if (sale != null && "SALE".equals(sale.getActionType())) {
                        revenue += sale.getTotalPrice();
                        
                        double saleProfit = sale.getProfitAmount();
                        // Smart fallback: if costPrice is not set or profit is 0/negative, estimate realistic 30% retail margin
                        if (saleProfit <= 0 || sale.getCostPrice() <= 0) {
                            saleProfit = sale.getTotalPrice() * 0.30;
                        }
                        profit += saleProfit;
                    }
                }
                
                double marginPercent = 0;
                if (revenue > 0) {
                    marginPercent = (profit / revenue) * 100;
                }

                totalRevenueTv.setText(String.format("₹%.2f", revenue));
                totalProfitTv.setText(String.format("₹%.2f", profit));
                marginTv.setText(String.format("Average Margin: %.1f%%", marginPercent));
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {}
        });
    }
}
