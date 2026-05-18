package com.example.my_inventory_2;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SaleAdapter extends RecyclerView.Adapter<SaleAdapter.SaleViewHolder> {

    public interface OnReceiptClickListener {
        void onPrintReceipt(Sale sale);
    }

    private final Context context;
    private final List<Sale> salesList;
    private final OnReceiptClickListener listener;
    private final SimpleDateFormat sdf;

    public SaleAdapter(Context context, List<Sale> salesList, OnReceiptClickListener listener) {
        this.context   = context;
        this.salesList = salesList;
        this.listener  = listener;
        this.sdf       = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
    }

    @NonNull
    @Override
    public SaleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_sale, parent, false);
        return new SaleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SaleViewHolder h, int position) {
        Sale s = salesList.get(position);

        h.invoiceTv.setText(s.getInvoiceNumber());
        h.dateTv.setText(sdf.format(new Date(s.getCreatedAt())));
        h.productNameTv.setText(s.getProductName());
        h.qtyPriceTv.setText(s.getQuantity() + " x ₹" + String.format("%.2f", s.getPricePerUnit()));
        h.totalTv.setText(String.format("₹%.2f", s.getTotalPrice()));
        h.typeTv.setText(s.getActionType() + " • " + s.getPaymentMethod());

        if ("SALE".equals(s.getActionType())) {
            h.typeTv.setTextColor(0xFF00AA00); // Green
            h.printBtn.setVisibility(View.VISIBLE);
        } else if ("RETURN".equals(s.getActionType())) {
            h.typeTv.setTextColor(0xFFFFAA00); // Orange
            h.printBtn.setVisibility(View.VISIBLE);
        } else {
            h.typeTv.setTextColor(0xFFAA0000); // Red
            h.printBtn.setVisibility(View.GONE);
        }

        h.soldByTv.setText("By: " + s.getSoldByName());
        h.printBtn.setOnClickListener(v -> { if (listener != null) listener.onPrintReceipt(s); });
    }

    @Override public int getItemCount() { return salesList.size(); }

    static class SaleViewHolder extends RecyclerView.ViewHolder {
        TextView invoiceTv, dateTv, productNameTv, qtyPriceTv, totalTv, typeTv, soldByTv;
        MaterialButton printBtn;

        SaleViewHolder(@NonNull View v) {
            super(v);
            invoiceTv     = v.findViewById(R.id.saleInvoiceTv);
            dateTv        = v.findViewById(R.id.saleDateTv);
            productNameTv = v.findViewById(R.id.saleProductNameTv);
            qtyPriceTv    = v.findViewById(R.id.saleQtyPriceTv);
            totalTv       = v.findViewById(R.id.saleTotalTv);
            typeTv        = v.findViewById(R.id.saleTypeTv);
            soldByTv      = v.findViewById(R.id.saleSoldByTv);
            printBtn      = v.findViewById(R.id.salePrintBtn);
        }
    }
}
