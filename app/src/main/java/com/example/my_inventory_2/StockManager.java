package com.example.my_inventory_2;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Dialog-based wrapper around InventoryMovementManager.
 * Keeps legacy call-sites working while delegating all Firebase writes
 * to the new transaction-safe InventoryMovementManager.
 */
public class StockManager {

    public static void showStockDialog(Context ctx, Product product,
                                       String ignoredUid, Runnable onComplete) {
        View view = LayoutInflater.from(ctx).inflate(R.layout.dialog_stock_in_out, null);
        TextInputEditText qtyEt  = view.findViewById(R.id.dialogQtyEt);
        TextInputEditText noteEt = view.findViewById(R.id.dialogNoteEt);

        new MaterialAlertDialogBuilder(ctx)
                .setTitle("Stock Movement — " + product.getName())
                .setView(view)
                .setPositiveButton("Confirm", (d, w) -> {
                    String qtyStr = qtyEt.getText() != null
                            ? qtyEt.getText().toString().trim() : "";
                    if (qtyStr.isEmpty()) {
                        Toast.makeText(ctx, "Enter a quantity", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int qty;
                    try { qty = Integer.parseInt(qtyStr); }
                    catch (NumberFormatException e) {
                        Toast.makeText(ctx, "Invalid number", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (qty <= 0) {
                        Toast.makeText(ctx, "Quantity must be > 0", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Determine movement type
                    String movementType = InventoryMovementManager.TYPE_IN;
                    // Simplified manual stock adjustment defaults to TYPE_IN
                    String note = noteEt.getText() != null
                            ? noteEt.getText().toString().trim() : "";

                    final String finalType = movementType;
                    InventoryMovementManager.perform(ctx, product,
                            finalType, qty, "CASH", note,
                            new InventoryMovementManager.Callback() {
                                @Override
                                public void onSuccess(String message, Sale sale) {
                                    Toast.makeText(ctx, message, Toast.LENGTH_SHORT).show();
                                    if (onComplete != null) onComplete.run();
                                }
                                @Override
                                public void onError(String errorMessage) {
                                    Toast.makeText(ctx, "Error: " + errorMessage,
                                            Toast.LENGTH_LONG).show();
                                }
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
