package com.example.my_inventory_2;

import android.content.Context;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

/**
 * Static utility — writes an audit entry to
 * companies/{companyId}/activity_logs.
 * All callers must pass a Context so the logger can read the session.
 */
public class ActivityLogger {

    public static void log(Context ctx, String action,
                           String targetId, String targetName, String details) {
        SessionManager sm = new SessionManager(ctx);
        String uid          = sm.getUid();
        String companyId    = sm.getCompanyId();
        String performedBy  = sm.getName();

        if (uid == null || companyId == null) return;

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("companies").child(companyId).child("activity_logs");
        String logId = ref.push().getKey();
        if (logId == null) return;

        ActivityLog entry = new ActivityLog(
                logId, action, targetId, targetName,
                details, System.currentTimeMillis(),
                uid, performedBy, "product", companyId);
        ref.child(logId).setValue(entry);
    }
}
