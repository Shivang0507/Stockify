package com.example.my_inventory_2;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.VH> {

    public interface Listener {
        void onEdit(Category cat);
        void onDelete(Category cat);
    }

    private final Context ctx;
    private final List<Category> list;
    private final Listener listener;

    public CategoryAdapter(Context ctx, List<Category> list, Listener listener) {
        this.ctx = ctx; this.list = list; this.listener = listener;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(ctx).inflate(R.layout.item_category, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Category cat = list.get(pos);
        h.name.setText(cat.getName());
        h.edit.setOnClickListener(v -> listener.onEdit(cat));
        h.delete.setOnClickListener(v -> listener.onDelete(cat));
    }

    @Override public int getItemCount() { return list.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView name;
        MaterialButton edit, delete;
        VH(@NonNull View v) {
            super(v);
            name   = v.findViewById(R.id.categoryNameTv);
            edit   = v.findViewById(R.id.editCategoryBtn);
            delete = v.findViewById(R.id.deleteCategoryBtn);
        }
    }
}
