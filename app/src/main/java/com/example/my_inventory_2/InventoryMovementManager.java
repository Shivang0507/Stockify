package com.example.my_inventory_2;

import android.content.Context;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

/**
 * Unified inventory movement manager.
 * Supports: IN, OUT, SALE, RETURN, DAMAGE.
 * Uses Firebase Transactions to prevent race conditions on stock quantity.
 */
public class InventoryMovementManager {

    public static final String TYPE_IN     = "IN";
    public static final String TYPE_OUT    = "OUT";
    public static final String TYPE_SALE   = "SALE";
    public static final String TYPE_RETURN = "RETURN";
    public static final String TYPE_DAMAGE = "DAMAGE";

    public interface Callback {
        void onSuccess(String message, Sale sale);
        void onError(String errorMessage);
    }

    /**
     * Performs a stock movement atomically.
     *
     * @param ctx           Activity/Fragment context (used to read session)
     * @param product       The product to update
     * @param movementType  One of TYPE_IN / TYPE_OUT / TYPE_SALE / TYPE_RETURN / TYPE_DAMAGE
     * @param quantity      Units to move (must be > 0)
     * @param paymentMethod "CASH" | "CARD" | "UPI" — only relevant for SALE
     * @param note          Optional free-text note
     * @param callback      Result callback (invoked on main thread by Firebase)
     */
    public static void perform(Context ctx, Product product,
                               String movementType, int quantity,
                               String paymentMethod, String note,
                               Callback callback) {

        SessionManager sm      = new SessionManager(ctx);
        String companyId       = sm.getCompanyId();
        String uid             = sm.getUid();
        String performedByName = sm.getName();

        if (companyId == null || uid == null) {
            if (callback != null) callback.onError("Session expired. Please log in again.");
            return;
        }

        DatabaseReference productQtyRef = FirebaseDatabase.getInstance()
                .getReference("companies")
                .child(companyId)
                .child("products")
                .child(product.getId())
                .child("quantity");

        productQtyRef.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                Integer currentQty = currentData.getValue(Integer.class);
                if (currentQty == null) currentQty = product.getQuantity();

                int newQty;
                switch (movementType) {
                    case TYPE_IN:
                    case TYPE_RETURN:
                        newQty = currentQty + quantity;
                        break;
                    case TYPE_OUT:
                    case TYPE_SALE:
                    case TYPE_DAMAGE:
                        if (quantity > currentQty) {
                            return Transaction.abort(); // Prevent negative stock
                        }
                        newQty = currentQty - quantity;
                        break;
                    default:
                        return Transaction.abort();
                }
                currentData.setValue(newQty);
                return Transaction.success(currentData);
            }

            @Override
            public void onComplete(DatabaseError error, boolean committed,
                                   DataSnapshot currentData) {
                if (!committed || error != null) {
                    String msg = error != null ? error.getMessage() : "Insufficient stock";
                    if (callback != null) callback.onError(msg);
                    return;
                }

                int newQty = (currentData != null && currentData.getValue(Integer.class) != null)
                        ? currentData.getValue(Integer.class) : 0;
                int prevQty = (movementType.equals(TYPE_IN) || movementType.equals(TYPE_RETURN))
                        ? newQty - quantity : newQty + quantity;

                // ── Write StockLog ──────────────────────────────────────────
                DatabaseReference logRef = FirebaseDatabase.getInstance()
                        .getReference("companies").child(companyId).child("stock_logs");
                String logId = logRef.push().getKey();
                if (logId != null) {
                    StockLog log = new StockLog(logId, product.getId(), product.getName(),
                            movementType, quantity, prevQty, newQty,
                            note, System.currentTimeMillis(),
                            uid, performedByName, companyId);
                    logRef.child(logId).setValue(log);
                }

                // ── Write ActivityLog ───────────────────────────────────────
                String details = movementType + " " + quantity + " | " + prevQty + " → " + newQty;
                ActivityLogger.log(ctx, movementType,
                        product.getId(), product.getName(), details);

                // ── Write Sale (for SALE / RETURN / DAMAGE) ─────────────────
                Sale sale = null;
                if (TYPE_SALE.equals(movementType)
                        || TYPE_RETURN.equals(movementType)
                        || TYPE_DAMAGE.equals(movementType)) {

                    double pricePerUnit = product.getSellingPrice();
                    double totalPrice   = pricePerUnit * quantity;

                    String invoiceNumber = generateInvoiceNumber();
                    sale = new Sale(null, invoiceNumber,
                            product.getId(), product.getName(),
                            quantity, pricePerUnit, totalPrice,
                            product.getCostPrice(),
                            paymentMethod != null ? paymentMethod : "CASH",
                            movementType, uid, performedByName,
                            companyId, System.currentTimeMillis());

                    DatabaseReference salesRef = FirebaseDatabase.getInstance()
                            .getReference("companies").child(companyId).child("sales");
                    String saleId = salesRef.push().getKey();
                    if (saleId != null) {
                        sale.setSaleId(saleId);
                        salesRef.child(saleId).setValue(sale);
                    }
                }

                String successMsg = buildMessage(movementType, quantity, newQty);
                Sale finalSale = sale;
                if (callback != null) callback.onSuccess(successMsg, finalSale);
            }
        });
    }

    // ── Helpers ────────────────────────────────────────────────────────────

    private static String generateInvoiceNumber() {
        String date = new SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(new Date());
        int rand = new Random().nextInt(9000) + 1000;
        return "INV-" + date + "-" + rand;
    }

    private static String buildMessage(String type, int qty, int newQty) {
        switch (type) {
            case TYPE_IN:     return "Stock In: +" + qty + " (Now: " + newQty + ")";
            case TYPE_OUT:    return "Stock Out: -" + qty + " (Now: " + newQty + ")";
            case TYPE_SALE:   return "Sale recorded: " + qty + " unit(s) (Stock: " + newQty + ")";
            case TYPE_RETURN: return "Return recorded: +" + qty + " (Stock: " + newQty + ")";
            case TYPE_DAMAGE: return "Damage recorded: -" + qty + " (Stock: " + newQty + ")";
            default:          return "Done. Stock: " + newQty;
        }
    }
}
