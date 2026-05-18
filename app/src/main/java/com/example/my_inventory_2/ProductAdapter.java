package com.example.my_inventory_2;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private static final int LOW_STOCK_THRESHOLD = 5;

    public interface OnProductActionListener {
        void onEdit(Product product);
        void onDelete(Product product);
        void onStock(Product product);
    }

    private final Context context;
    private final List<Product> productList;
    private final OnProductActionListener listener;
    private boolean canDelete = true;

    public ProductAdapter(Context context, List<Product> productList,
                          OnProductActionListener listener) {
        this.context = context;
        this.productList = productList;
        this.listener = listener;
    }

    public void setCanDelete(boolean canDelete) {
        this.canDelete = canDelete;
    }

    @NonNull @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder h, int position) {
        Product p = productList.get(position);

        h.productNameTv.setText(p.getName());

        // Show selling price
        double displayPrice = p.getSellingPrice();
        h.productPriceTv.setText(String.format("₹%.2f", displayPrice));

        h.productQtyTv.setText("Qty: " + p.getQuantity());
        h.productBarcodeTv.setText(
                p.getBarcode() != null && !p.getBarcode().isEmpty()
                        ? "Barcode: " + p.getBarcode() : "");

        // SKU tag
        if (h.skuTv != null) {
            boolean hasSku = p.getSku() != null && !p.getSku().isEmpty();
            h.skuTv.setVisibility(hasSku ? View.VISIBLE : View.GONE);
            if (hasSku) h.skuTv.setText("SKU: " + p.getSku());
        }

        // Stock status chip
        boolean isOut = p.getQuantity() == 0;
        boolean isLow = p.getQuantity() > 0 && p.getQuantity() <= LOW_STOCK_THRESHOLD;
        if (isOut) {
            h.statusChip.setText("Out of Stock");
            h.statusChip.setChipBackgroundColorResource(R.color.color_low_stock_bg);
            h.statusChip.setTextColor(context.getColor(R.color.color_low_stock));
        } else if (isLow) {
            h.statusChip.setText("Low Stock");
            h.statusChip.setChipBackgroundColorResource(R.color.color_low_stock_bg);
            h.statusChip.setTextColor(context.getColor(R.color.color_low_stock));
        } else {
            h.statusChip.setText("In Stock");
            h.statusChip.setChipBackgroundColorResource(R.color.color_in_stock_bg);
            h.statusChip.setTextColor(context.getColor(R.color.color_in_stock));
        }

        // Image
        if (p.getImageUrl() != null && !p.getImageUrl().isEmpty()) {
            Glide.with(context).load(p.getImageUrl()).centerCrop()
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(h.productImageThumbnail);
        } else {
            h.productImageThumbnail.setImageResource(android.R.drawable.ic_menu_gallery);
            Glide.with(context).clear(h.productImageThumbnail);
        }

        // Category tag
        h.categoryTv.setText(p.getCategoryName() != null && !p.getCategoryName().isEmpty()
                ? p.getCategoryName() : "");
        h.categoryTv.setVisibility(p.getCategoryName() != null
                && !p.getCategoryName().isEmpty() ? View.VISIBLE : View.GONE);

        // RBAC — hide delete for non-admin
        h.deleteBtn.setVisibility(canDelete ? View.VISIBLE : View.GONE);

        h.editBtn.setOnClickListener(v   -> { if (listener != null) listener.onEdit(p); });
        h.deleteBtn.setOnClickListener(v -> { if (listener != null) listener.onDelete(p); });
        h.stockBtn.setOnClickListener(v  -> { if (listener != null) listener.onStock(p); });
    }

    @Override public int getItemCount() { return productList.size(); }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView  productNameTv, productQtyTv, productPriceTv,
                  productBarcodeTv, categoryTv, skuTv;
        ImageView productImageThumbnail;
        Chip      statusChip;
        MaterialButton editBtn, deleteBtn, stockBtn;

        ProductViewHolder(@NonNull View v) {
            super(v);
            productNameTv         = v.findViewById(R.id.productNameTv);
            productQtyTv          = v.findViewById(R.id.productQtyTv);
            productPriceTv        = v.findViewById(R.id.productPriceTv);
            productBarcodeTv      = v.findViewById(R.id.productBarcodeTv);
            categoryTv            = v.findViewById(R.id.categoryTagTv);
            skuTv                 = v.findViewById(R.id.skuTagTv);
            productImageThumbnail = v.findViewById(R.id.productImageThumbnail);
            statusChip            = v.findViewById(R.id.statusChip);
            editBtn               = v.findViewById(R.id.editBtn);
            deleteBtn             = v.findViewById(R.id.deleteBtn);
            stockBtn              = v.findViewById(R.id.stockBtn);
        }
    }
}
