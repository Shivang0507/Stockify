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

public class ActivityLogAdapter extends RecyclerView.Adapter<ActivityLogAdapter.VH> {

    private final Context ctx;
    private final List<ActivityLog> list;
    private final SimpleDateFormat sdf =
            new SimpleDateFormat("dd MMM yyyy  HH:mm", Locale.getDefault());

    public ActivityLogAdapter(Context ctx, List<ActivityLog> list) {
        this.ctx = ctx; this.list = list;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(ctx).inflate(R.layout.item_activity_log, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        ActivityLog log = list.get(pos);

        // Color and label by action type
        int color;
        String label;
        switch (log.getAction()) {
            case ActivityLog.ACTION_PRODUCT_ADDED:
                color = Color.parseColor("#7B7BFF"); label = "✚  Product Added";   break;
            case ActivityLog.ACTION_PRODUCT_UPDATED:
                color = Color.parseColor("#FFC107"); label = "✎  Product Updated"; break;
            case ActivityLog.ACTION_PRODUCT_DELETED:
                color = Color.parseColor("#FF6B6B"); label = "✖  Product Deleted"; break;
            case ActivityLog.ACTION_STOCK_IN:
                color = Color.parseColor("#4CAF50"); label = "↑  Stock In";         break;
            case ActivityLog.ACTION_STOCK_OUT:
                color = Color.parseColor("#FF9800"); label = "↓  Stock Out";        break;
            default:
                color = Color.LTGRAY;                label = log.getAction();
        }

        h.dot.setBackgroundColor(color);
        h.action.setText(label);
        h.action.setTextColor(color);
        h.product.setText(log.getProductName() != null ? log.getProductName() : "");
        h.details.setText(log.getDetails() != null ? log.getDetails() : "");
        h.time.setText(sdf.format(new Date(log.getTimestamp())));
    }

    @Override public int getItemCount() { return list.size(); }

    static class VH extends RecyclerView.ViewHolder {
        View dot;
        TextView action, product, details, time;
        VH(@NonNull View v) {
            super(v);
            dot     = v.findViewById(R.id.actionDot);
            action  = v.findViewById(R.id.logActionTv);
            product = v.findViewById(R.id.logProductTv);
            details = v.findViewById(R.id.logDetailsTv);
            time    = v.findViewById(R.id.logTimeTv);
        }
    }
}
