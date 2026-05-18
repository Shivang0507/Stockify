package com.example.my_inventory_2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardActivity extends AppCompatActivity {

    // Stats
    private TextView totalProductsTv, lowStockCountTv, outOfStockTv,
            inventoryValueTv, todayRevenueTv, totalSalesTv, companyNameTv;
    private Chip roleChip;

    // Navigation
    private MaterialButton viewBtn, addBtn, logoutBtn, catBtn, supplierBtn,
            stockLogBtn, activityLogBtn, salesHistoryBtn, manageUsersBtn;
    private FloatingActionButton quickSellFab;

    // Low stock list
    private RecyclerView lowStockRecyclerView;
    private ProductAdapter adapter;
    private final List<Product> lowStockList = new ArrayList<>();

    // Chart
    private LineChart revenueChart;

    private DatabaseReference productsRef, salesRef;
    private String companyId;
    private static final int LOW_THRESHOLD = 5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Auth guard
        if (FirebaseAuth.getInstance().getCurrentUser() == null) { redirectToLogin(); return; }
        SessionManager sm = new SessionManager(this);
        companyId = sm.getCompanyId();
        if (companyId == null) { redirectToLogin(); return; }

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayShowTitleEnabled(false);

        // Stat TextViews
        totalProductsTv  = findViewById(R.id.totalProductsTv);
        lowStockCountTv  = findViewById(R.id.lowStockCountTv);
        outOfStockTv     = findViewById(R.id.outOfStockTv);
        inventoryValueTv = findViewById(R.id.inventoryValueTv);
        todayRevenueTv   = findViewById(R.id.todayRevenueTv);
        totalSalesTv     = findViewById(R.id.totalSalesTv);
        companyNameTv    = findViewById(R.id.companyNameTv);
        roleChip         = findViewById(R.id.roleChip);

        // Buttons
        viewBtn          = findViewById(R.id.viewProductsBtn);
        addBtn           = findViewById(R.id.addProductBtn);
        logoutBtn        = findViewById(R.id.logoutBtn);
        catBtn           = findViewById(R.id.categoryBtn);
        supplierBtn      = findViewById(R.id.supplierBtn);
        stockLogBtn      = findViewById(R.id.stockLogBtn);
        activityLogBtn   = findViewById(R.id.activityLogBtn);
        salesHistoryBtn  = findViewById(R.id.salesHistoryBtn);
        manageUsersBtn   = findViewById(R.id.manageUsersBtn);
        quickSellFab     = findViewById(R.id.quickSellFab);

        // Low stock RecyclerView
        lowStockRecyclerView = findViewById(R.id.lowStockRecyclerView);
        lowStockRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(this, lowStockList, new ProductAdapter.OnProductActionListener() {
            @Override public void onEdit(Product p) {
                Intent i = new Intent(DashboardActivity.this, EditProductActivity.class);
                i.putExtra("productId", p.getId());
                startActivity(i);
            }
            @Override public void onDelete(Product p) {
                if (!RoleManager.canDelete(DashboardActivity.this)) {
                    Toast.makeText(DashboardActivity.this, "Admin only", Toast.LENGTH_SHORT).show();
                    return;
                }
                DatabaseReference ref = FirebaseDatabase.getInstance()
                        .getReference("companies").child(companyId).child("products");
                ref.child(p.getId()).child("deleted").setValue(true)
                        .addOnSuccessListener(u -> {
                            ActivityLogger.log(DashboardActivity.this,
                                    ActivityLog.ACTION_PRODUCT_DELETED,
                                    p.getId(), p.getName(), "Deleted from dashboard");
                            Toast.makeText(DashboardActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
                        });
            }
            @Override public void onStock(Product p) {
                StockManager.showStockDialog(DashboardActivity.this, p, null, null);
            }
        });
        adapter.setCanDelete(RoleManager.canDelete(this));
        lowStockRecyclerView.setAdapter(adapter);

        // Chart
        revenueChart = findViewById(R.id.revenueChart);
        setupChartStyle();

        // Company name + role
        companyNameTv.setText(sm.getCompanyName());
        roleChip.setText(RoleManager.getRoleLabel(this));

        // RBAC — hide admin-only buttons
        if (!RoleManager.isAdmin(this)) {
            manageUsersBtn.setVisibility(View.GONE);
            if (!RoleManager.canWrite(this)) {
                addBtn.setVisibility(View.GONE);
                quickSellFab.setVisibility(View.GONE);
            }
        }

        // Firebase refs
        productsRef = FirebaseDatabase.getInstance()
                .getReference("companies").child(companyId).child("products");
        salesRef = FirebaseDatabase.getInstance()
                .getReference("companies").child(companyId).child("sales");

        loadProductStats();
        loadSalesStats();

        // Click listeners
        viewBtn.setOnClickListener(v ->
                startActivity(new Intent(this, ViewProductsActivity.class)));
        addBtn.setOnClickListener(v ->
                startActivity(new Intent(this, AddProductActivity.class)));
        catBtn.setOnClickListener(v ->
                startActivity(new Intent(this, CategoryActivity.class)));
        supplierBtn.setOnClickListener(v ->
                startActivity(new Intent(this, SupplierActivity.class)));
        stockLogBtn.setOnClickListener(v ->
                startActivity(new Intent(this, StockLogActivity.class)));
        activityLogBtn.setOnClickListener(v ->
                startActivity(new Intent(this, ActivityLogActivity.class)));
        salesHistoryBtn.setOnClickListener(v ->
                startActivity(new Intent(this, SalesHistoryActivity.class)));
        manageUsersBtn.setOnClickListener(v ->
                startActivity(new Intent(this, UserManagementActivity.class)));

        quickSellFab.setOnClickListener(v -> {
            QuickSellBottomSheetFragment sheet = new QuickSellBottomSheetFragment();
            sheet.show(getSupportFragmentManager(), "QuickSell");
        });

        logoutBtn.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            new SessionManager(this).clearSession();
            redirectToLogin();
        });
    }

    // ── Product Stats ─────────────────────────────────────────────────────────
    private void loadProductStats() {
        productsRef.addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                int total = 0, low = 0, outOf = 0;
                double inventoryValue = 0;
                lowStockList.clear();

                for (DataSnapshot ds : snap.getChildren()) {
                    Product p = ds.getValue(Product.class);
                    if (p == null || p.isDeleted()) continue;
                    p.setId(ds.getKey());
                    total++;
                    inventoryValue += p.getSellingPrice() * p.getQuantity();
                    if (p.getQuantity() == 0) {
                        outOf++;
                    } else if (p.getQuantity() <= LOW_THRESHOLD) {
                        low++;
                        lowStockList.add(p);
                    }
                }
                totalProductsTv.setText(String.valueOf(total));
                lowStockCountTv.setText(String.valueOf(low));
                outOfStockTv.setText(String.valueOf(outOf));
                inventoryValueTv.setText(String.format("₹%.0f", inventoryValue));
                adapter.notifyDataSetChanged();
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {
                Toast.makeText(DashboardActivity.this, "Failed to load data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ── Sales Stats ───────────────────────────────────────────────────────────
    private void loadSalesStats() {
        salesRef.addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                double todayRevenue = 0;
                int totalSales = 0;

                // For chart — last 7 days
                Map<String, Double> last7Days = buildLast7DaysMap();
                SimpleDateFormat sdf = new SimpleDateFormat("MM/dd", Locale.getDefault());

                long todayStart = getTodayStartMillis();

                for (DataSnapshot ds : snap.getChildren()) {
                    Sale sale = ds.getValue(Sale.class);
                    if (sale == null || !"SALE".equals(sale.getActionType())) continue;
                    totalSales++;
                    if (sale.getCreatedAt() >= todayStart) {
                        todayRevenue += sale.getTotalPrice();
                    }
                    // Chart bucket
                    String dayKey = sdf.format(new Date(sale.getCreatedAt()));
                    if (last7Days.containsKey(dayKey)) {
                        last7Days.put(dayKey, last7Days.get(dayKey) + sale.getTotalPrice());
                    }
                }

                todayRevenueTv.setText(String.format("₹%.0f", todayRevenue));
                totalSalesTv.setText(String.valueOf(totalSales));
                updateChart(last7Days);
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {}
        });
    }

    // ── Chart ─────────────────────────────────────────────────────────────────
    private void setupChartStyle() {
        if (revenueChart == null) return;
        revenueChart.getDescription().setEnabled(false);
        revenueChart.setDrawGridBackground(false);
        revenueChart.getLegend().setEnabled(false);
        revenueChart.getAxisRight().setEnabled(false);
        XAxis xAxis = revenueChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);
        revenueChart.getAxisLeft().setDrawGridLines(true);
        revenueChart.getAxisLeft().setGridColor(0x22000000);
        revenueChart.setTouchEnabled(true);
        revenueChart.setPinchZoom(false);
        revenueChart.animateX(600);
    }

    private void updateChart(Map<String, Double> data) {
        if (revenueChart == null) return;
        List<Entry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>(data.keySet());
        for (int i = 0; i < labels.size(); i++) {
            entries.add(new Entry(i, data.get(labels.get(i)).floatValue()));
        }
        LineDataSet dataSet = new LineDataSet(entries, "Revenue");
        dataSet.setColor(0xFF2F2FE4);
        dataSet.setCircleColor(0xFF2F2FE4);
        dataSet.setLineWidth(2.5f);
        dataSet.setCircleRadius(4f);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(0xFF2F2FE4);
        dataSet.setFillAlpha(30);

        revenueChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        revenueChart.setData(new LineData(dataSet));
        revenueChart.invalidate();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private Map<String, Double> buildLast7DaysMap() {
        Map<String, Double> map = new LinkedHashMap<>();
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd", Locale.getDefault());
        Calendar cal = Calendar.getInstance();
        for (int i = 6; i >= 0; i--) {
            cal.setTime(new Date());
            cal.add(Calendar.DAY_OF_YEAR, -i);
            map.put(sdf.format(cal.getTime()), 0.0);
        }
        return map;
    }

    private long getTodayStartMillis() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    private void redirectToLogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
