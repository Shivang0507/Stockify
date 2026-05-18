package com.example.my_inventory_2;

import android.content.Context;
import android.graphics.Color;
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

public class StockLogAdapter extends RecyclerView.Adapter<StockLogAdapter.VH> {

    private final Context ctx;
    private final List<StockLog> list;
    private final SimpleDateFormat sdf =
            new SimpleDateFormat("dd MMM yyyy  HH:mm", Locale.getDefault());

    public StockLogAdapter(Context ctx, List<StockLog> list) {
        this.ctx = ctx; this.list = list;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(ctx).inflate(R.layout.item_stock_log, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        StockLog log = list.get(pos);
        boolean isIn = "IN".equals(log.getType());

        h.badge.setText(isIn ? "IN" : "OUT");
        h.badge.setBackgroundResource(isIn ? R.drawable.bg_logo_circle : 0);
        h.badge.setBackgroundColor(isIn ? 0 : Color.parseColor("#BA1A1A"));

        h.productName.setText(log.getProductName());
        h.detail.setText(log.getPreviousQuantity() + " → " + log.getNewQuantity()
                + (log.getNote() != null && !log.getNote().isEmpty()
                   ? "  |  " + log.getNote() : ""));
        h.time.setText(sdf.format(new Date(log.getTimestamp())));

        String sign = isIn ? "+" : "-";
        h.qty.setText(sign + log.getQuantity());
        h.qty.setTextColor(isIn ? Color.parseColor("#7B7BFF") : Color.parseColor("#FF6B6B"));
    }

    @Override public int getItemCount() { return list.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView badge, productName, detail, time, qty;
        VH(@NonNull View v) {
            super(v);
            badge       = v.findViewById(R.id.stockTypeBadge);
            productName = v.findViewById(R.id.stockProductNameTv);
            detail      = v.findViewById(R.id.stockDetailTv);
            time        = v.findViewById(R.id.stockTimeTv);
            qty         = v.findViewById(R.id.stockQtyTv);
        }
    }
}
