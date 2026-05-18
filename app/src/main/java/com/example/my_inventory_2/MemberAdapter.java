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

public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.MemberViewHolder> {

    public interface OnMemberActionListener {
        void onChangeRole(User user);
        void onRemove(User user);
    }

    private final Context context;
    private final List<User> userList;
    private final OnMemberActionListener listener;

    public MemberAdapter(Context context, List<User> userList, OnMemberActionListener listener) {
        this.context = context;
        this.userList = userList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_member, parent, false);
        return new MemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder h, int position) {
        User u = userList.get(position);

        h.nameTv.setText(u.getName());
        h.emailTv.setText(u.getEmail());
        
        String roleStr = "Unknown";
        if (SessionManager.ROLE_ADMIN.equals(u.getRole())) {
            roleStr = "Admin";
            h.roleTv.setTextColor(0xFF2F2FE4); // Blue
        } else if (SessionManager.ROLE_STAFF.equals(u.getRole())) {
            roleStr = "Staff";
            h.roleTv.setTextColor(0xFF00AA00); // Green
        } else if (SessionManager.ROLE_VIEWER.equals(u.getRole())) {
            roleStr = "Viewer";
            h.roleTv.setTextColor(0xFF555555); // Grey
        }
        h.roleTv.setText(roleStr);

        h.changeRoleBtn.setOnClickListener(v -> { if (listener != null) listener.onChangeRole(u); });
        h.removeBtn.setOnClickListener(v -> { if (listener != null) listener.onRemove(u); });
    }

    @Override public int getItemCount() { return userList.size(); }

    static class MemberViewHolder extends RecyclerView.ViewHolder {
        TextView nameTv, emailTv, roleTv;
        MaterialButton changeRoleBtn, removeBtn;

        MemberViewHolder(@NonNull View v) {
            super(v);
            nameTv        = v.findViewById(R.id.memberNameTv);
            emailTv       = v.findViewById(R.id.memberEmailTv);
            roleTv        = v.findViewById(R.id.memberRoleTv);
            changeRoleBtn = v.findViewById(R.id.changeRoleBtn);
            removeBtn     = v.findViewById(R.id.removeBtn);
        }
    }
}
