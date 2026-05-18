package com.example.my_inventory_2;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;

public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_profile, container, false);

        TextView nameTv = v.findViewById(R.id.profileNameTv);
        TextView roleTv = v.findViewById(R.id.profileRoleTv);
        MaterialButton manageUsersBtn = v.findViewById(R.id.manageUsersBtn);
        MaterialButton companySettingsBtn = v.findViewById(R.id.companySettingsBtn);
        MaterialButton logoutBtn = v.findViewById(R.id.logoutBtn);

        SessionManager sm = new SessionManager(requireContext());
        if (!sm.hasCompany()) {
            return v;
        }
        nameTv.setText(sm.getName() + " (" + sm.getCompanyName() + ")");
        roleTv.setText(RoleManager.getRoleLabel(requireContext()));

        if (!RoleManager.isAdmin(requireContext())) {
            manageUsersBtn.setVisibility(View.GONE);
            companySettingsBtn.setVisibility(View.GONE);
        }

        manageUsersBtn.setOnClickListener(v1 -> startActivity(new Intent(requireContext(), UserManagementActivity.class)));
        companySettingsBtn.setOnClickListener(v1 -> startActivity(new Intent(requireContext(), CompanySettingsActivity.class)));

        logoutBtn.setOnClickListener(v1 -> {
            FirebaseAuth.getInstance().signOut();
            sm.clearSession();
            Intent i = new Intent(requireContext(), LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });

        return v;
    }
}
