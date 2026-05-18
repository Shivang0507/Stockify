package com.example.my_inventory_2;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.activity.result.ActivityResultLauncher;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardFragment extends Fragment {

    private TextView totalProductsTv, lowStockCountTv, outOfStockTv,
            inventoryValueTv, todayRevenueTv, totalSalesTv, companyNameTv;
    private Chip roleChip;

    private MaterialButton viewBtn, addBtn, logoutBtn, catBtn, supplierBtn,
            stockLogBtn, activityLogBtn, salesHistoryBtn, manageUsersBtn;
    private FloatingActionButton quickSellFab;

    private RecyclerView lowStockRecyclerView;
    private ProductAdapter adapter;
    private final List<Product> lowStockList = new ArrayList<>();
    private LineChart revenueChart;

    private DatabaseReference productsRef, salesRef;
    private String companyId;
    private static final int LOW_THRESHOLD = 5;
    private SessionManager sm;

    private final ActivityResultLauncher<ScanOptions> barcodeLauncher =
            registerForActivityResult(new ScanContract(), result -> {
                if (result.getContents() != null && isAdded()) {
                    String barcode = result.getContents().trim();
                    searchProductByBarcodeAndOpenSheet(barcode);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.activity_dashboard, container, false);

        sm = new SessionManager(requireContext());
        companyId = sm.getCompanyId();
        if (companyId == null) {
            return v;
        }

        totalProductsTv  = v.findViewById(R.id.totalProductsTv);
        lowStockCountTv  = v.findViewById(R.id.lowStockCountTv);
        outOfStockTv     = v.findViewById(R.id.outOfStockTv);
        inventoryValueTv = v.findViewById(R.id.inventoryValueTv);
        todayRevenueTv   = v.findViewById(R.id.todayRevenueTv);
        totalSalesTv     = v.findViewById(R.id.totalSalesTv);
        companyNameTv    = v.findViewById(R.id.companyNameTv);
        roleChip         = v.findViewById(R.id.roleChip);

        viewBtn          = v.findViewById(R.id.viewProductsBtn);
        addBtn           = v.findViewById(R.id.addProductBtn);
        logoutBtn        = v.findViewById(R.id.logoutBtn);
        catBtn           = v.findViewById(R.id.categoryBtn);
        supplierBtn      = v.findViewById(R.id.supplierBtn);
        stockLogBtn      = v.findViewById(R.id.stockLogBtn);
        activityLogBtn   = v.findViewById(R.id.activityLogBtn);
        salesHistoryBtn  = v.findViewById(R.id.salesHistoryBtn);
        manageUsersBtn   = v.findViewById(R.id.manageUsersBtn);
        quickSellFab     = v.findViewById(R.id.quickSellFab);

        lowStockRecyclerView = v.findViewById(R.id.lowStockRecyclerView);
        lowStockRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ProductAdapter(requireContext(), lowStockList, new ProductAdapter.OnProductActionListener() {
            @Override public void onEdit(Product p) {
                Intent i = new Intent(requireContext(), EditProductActivity.class);
                i.putExtra("productId", p.getId());
                startActivity(i);
            }
            @Override public void onDelete(Product p) {}
            @Override public void onStock(Product p) {}
        });
        lowStockRecyclerView.setAdapter(adapter);

        revenueChart = v.findViewById(R.id.revenueChart);
        setupChartStyle();

        companyNameTv.setText(sm.getCompanyName());
        roleChip.setText(RoleManager.getRoleLabel(requireContext()));

        if (!RoleManager.isAdmin(requireContext())) {
            manageUsersBtn.setVisibility(View.GONE);
            if (!RoleManager.canWrite(requireContext())) {
                addBtn.setVisibility(View.GONE);
                quickSellFab.setVisibility(View.GONE);
            }
        }

        productsRef = FirebaseDatabase.getInstance()
                .getReference("companies").child(companyId).child("products");
        salesRef = FirebaseDatabase.getInstance()
                .getReference("companies").child(companyId).child("sales");

        loadProductStats();
        loadSalesStats();

        // Some features remain full Activities for now
        addBtn.setOnClickListener(v1 -> startActivity(new Intent(requireContext(), AddProductActivity.class)));
        catBtn.setOnClickListener(v1 -> startActivity(new Intent(requireContext(), CategoryActivity.class)));
        supplierBtn.setOnClickListener(v1 -> startActivity(new Intent(requireContext(), SupplierActivity.class)));
        stockLogBtn.setOnClickListener(v1 -> startActivity(new Intent(requireContext(), StockLogActivity.class)));
        activityLogBtn.setOnClickListener(v1 -> startActivity(new Intent(requireContext(), ActivityLogActivity.class)));
        manageUsersBtn.setOnClickListener(v1 -> startActivity(new Intent(requireContext(), UserManagementActivity.class)));

        // Hide redundant ones if using BottomNav
        viewBtn.setVisibility(View.GONE);
        salesHistoryBtn.setVisibility(View.GONE);
        logoutBtn.setVisibility(View.GONE);

        quickSellFab.setOnClickListener(v1 -> {
            barcodeLauncher.launch(new ScanOptions()
                    .setBeepEnabled(true)
                    .setPrompt("Align product barcode to sell")
                    .setCameraId(0)
                    .setOrientationLocked(false));
        });

        return v;
    }

    private void searchProductByBarcodeAndOpenSheet(String barcode) {
        if (companyId == null) {
            Toast.makeText(requireContext(), "Error: No active company found.", Toast.LENGTH_SHORT).show();
            return;
        }
        String barcodeLC = barcode.toLowerCase();
        productsRef.orderByChild("barcodeLowercase").equalTo(barcodeLC)
                .limitToFirst(1)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snap) {
                        if (!isAdded()) return;
                        if (snap.exists()) {
                            for (DataSnapshot ds : snap.getChildren()) {
                                Product p = ds.getValue(Product.class);
                                if (p != null) {
                                    p.setId(ds.getKey());
                                    QuickSellBottomSheetFragment sheet = QuickSellBottomSheetFragment.forProduct(p.getId());
                                    sheet.show(getChildFragmentManager(), "QuickSell");
                                    return;
                                }
                            }
                        }
                        Toast.makeText(requireContext(), "Product Not Found for barcode: " + barcode, Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError e) {
                        if (isAdded()) {
                            Toast.makeText(requireContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void loadProductStats() {
        productsRef.addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                if (!isAdded()) return;
                int total = 0, low = 0, outOf = 0;
                double inventoryValue = 0;
                lowStockList.clear();

                for (DataSnapshot ds : snap.getChildren()) {
                    Product p = ds.getValue(Product.class);
                    if (p == null || p.isDeleted()) continue;
                    p.setId(ds.getKey());
                    total++;
                    inventoryValue += p.getSellingPrice() * p.getQuantity();
                    if (p.getQuantity() == 0) outOf++;
                    else if (p.getQuantity() <= LOW_THRESHOLD) {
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
            @Override public void onCancelled(@NonNull DatabaseError e) {}
        });
    }

    private void loadSalesStats() {
        salesRef.addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                if (!isAdded()) return;
                double todayRevenue = 0;
                int totalSales = 0;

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
}
