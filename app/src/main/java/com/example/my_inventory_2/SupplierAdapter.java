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

public class SupplierAdapter extends RecyclerView.Adapter<SupplierAdapter.VH> {

    public interface Listener {
        void onEdit(Supplier s);
        void onDelete(Supplier s);
    }

    private final Context ctx;
    private final List<Supplier> list;
    private final Listener listener;

    public SupplierAdapter(Context ctx, List<Supplier> list, Listener listener) {
        this.ctx = ctx; this.list = list; this.listener = listener;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(ctx).inflate(R.layout.item_supplier, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Supplier s = list.get(pos);
        h.name.setText(s.getName());
        h.phone.setText(s.getPhone() != null ? "📞 " + s.getPhone() : "");
        h.email.setText(s.getEmail() != null ? s.getEmail() : "");
        h.edit.setOnClickListener(v -> listener.onEdit(s));
        h.delete.setOnClickListener(v -> listener.onDelete(s));
    }

    @Override public int getItemCount() { return list.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, phone, email;
        MaterialButton edit, delete;
        VH(@NonNull View v) {
            super(v);
            name   = v.findViewById(R.id.supplierNameTv);
            phone  = v.findViewById(R.id.supplierPhoneTv);
            email  = v.findViewById(R.id.supplierEmailTv);
            edit   = v.findViewById(R.id.editSupplierBtn);
            delete = v.findViewById(R.id.deleteSupplierBtn);
        }
    }
}
