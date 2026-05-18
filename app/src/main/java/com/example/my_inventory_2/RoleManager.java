package com.example.my_inventory_2;

import android.content.Context;

/**
 * Centralised role-check utility.
 * Always reads the live session from SharedPreferences via SessionManager.
 */
public class RoleManager {

    public static boolean isAdmin(Context ctx) {
        return new SessionManager(ctx).isAdmin();
    }

    public static boolean isStaff(Context ctx) {
        return new SessionManager(ctx).isStaff();
    }

    public static boolean isViewer(Context ctx) {
        return new SessionManager(ctx).isViewer();
    }

    /** Admin OR Staff can write inventory data. */
    public static boolean canWrite(Context ctx) {
        SessionManager sm = new SessionManager(ctx);
        return sm.isAdmin() || sm.isStaff();
    }

    /** Only Admin may delete records. */
    public static boolean canDelete(Context ctx) {
        return new SessionManager(ctx).isAdmin();
    }

    /** Only Admin may manage company members. */
    public static boolean canManageUsers(Context ctx) {
        return new SessionManager(ctx).isAdmin();
    }

    /** Only Admin may access company settings. */
    public static boolean canViewSettings(Context ctx) {
        return new SessionManager(ctx).isAdmin();
    }

    /** Returns a display label for the current role. */
    public static String getRoleLabel(Context ctx) {
        SessionManager sm = new SessionManager(ctx);
        if (sm.isAdmin())  return "Admin";
        if (sm.isStaff())  return "Staff";
        if (sm.isViewer()) return "Viewer";
        return "Unknown";
    }
}
