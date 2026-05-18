package com.example.my_inventory_2;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "MyInventorySession";
    private static final String KEY_UID = "uid";
    private static final String KEY_COMPANY_ID = "companyId";
    private static final String KEY_COMPANY_NAME = "companyName";
    private static final String KEY_ROLE = "role";
    private static final String KEY_NAME = "userName";

    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_STAFF = "staff";
    public static final String ROLE_VIEWER = "viewer";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(String uid, String companyId, String companyName, String role, String name) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_UID, uid);
        editor.putString(KEY_COMPANY_ID, companyId);
        editor.putString(KEY_COMPANY_NAME, companyName);
        editor.putString(KEY_ROLE, role);
        editor.putString(KEY_NAME, name);
        editor.apply();
    }

    public String getUid() {
        return prefs.getString(KEY_UID, null);
    }

    public String getCompanyId() {
        return prefs.getString(KEY_COMPANY_ID, null);
    }

    public String getCompanyName() {
        return prefs.getString(KEY_COMPANY_NAME, "My Company");
    }

    public String getRole() {
        return prefs.getString(KEY_ROLE, null);
    }

    public String getName() {
        return prefs.getString(KEY_NAME, "User");
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(getRole());
    }

    public boolean isStaff() {
        return ROLE_STAFF.equals(getRole());
    }

    public boolean isViewer() {
        return ROLE_VIEWER.equals(getRole());
    }

    public boolean hasCompany() {
        return getCompanyId() != null && !getCompanyId().isEmpty();
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }
}
