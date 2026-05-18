package com.example.my_inventory_2;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PurchaseAdapter extends RecyclerView.Adapter<PurchaseAdapter.PurchaseViewHolder> {

    private final Context context;
    private final List<Purchase> purchaseList;
    private final SimpleDateFormat sdf;

    public PurchaseAdapter(Context context, List<Purchase> purchaseList) {
        this.context = context;
        this.purchaseList = purchaseList;
        this.sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
    }

    @NonNull
    @Override
    public PurchaseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_purchase, parent, false);
        return new PurchaseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PurchaseViewHolder h, int position) {
        Purchase p = purchaseList.get(position);

        h.productNameTv.setText(p.getProductName());
        h.supplierNameTv.setText("From: " + p.getSupplierName());
        h.dateTv.setText(sdf.format(new Date(p.getTimestamp())));
        h.qtyCostTv.setText(p.getQuantity() + " x ₹" + String.format("%.2f", p.getCostPrice()));
        h.totalTv.setText(String.format("₹%.2f", p.getTotalCost()));
        h.purchasedByTv.setText("By: " + p.getPurchasedBy());
    }

    @Override
    public int getItemCount() { return purchaseList.size(); }

    static class PurchaseViewHolder extends RecyclerView.ViewHolder {
        TextView productNameTv, supplierNameTv, dateTv, qtyCostTv, totalTv, purchasedByTv;

        PurchaseViewHolder(@NonNull View v) {
            super(v);
            productNameTv  = v.findViewById(R.id.purchaseProductNameTv);
            supplierNameTv = v.findViewById(R.id.purchaseSupplierNameTv);
            dateTv         = v.findViewById(R.id.purchaseDateTv);
            qtyCostTv      = v.findViewById(R.id.purchaseQtyCostTv);
            totalTv        = v.findViewById(R.id.purchaseTotalTv);
            purchasedByTv  = v.findViewById(R.id.purchaseByTv);
        }
    }
}
