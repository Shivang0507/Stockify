package com.example.my_inventory_2;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ReceiptGenerator {

    /** Generates an 80mm thermal receipt PDF and opens it. */
    public static void generate(Context ctx, Sale sale, String companyName) {
        // 80mm receipt = ~300 pixels wide @ 96dpi. Let's use 380px wide for a bit more clarity
        int PAGE_WIDTH  = 380;
        int PAGE_HEIGHT = 500; // dynamic depending on items, but single item is small

        PdfDocument pdfDocument = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint paint = new Paint();
        paint.setColor(Color.BLACK);

        int y = 40;
        int xCenter = PAGE_WIDTH / 2;

        // Company Name (Header)
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(24f);
        canvas.drawText(companyName, xCenter, y, paint);
        y += 30;

        // Invoice Header
        paint.setTextSize(14f);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        canvas.drawText("Tax Invoice / Receipt", xCenter, y, paint);
        y += 20;

        // Divider
        paint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText("---------------------------------------------------------", 10, y, paint);
        y += 20;

        // Details
        paint.setTextSize(12f);
        canvas.drawText("Invoice : " + sale.getInvoiceNumber(), 10, y, paint);
        y += 20;
        String dateStr = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(new Date(sale.getCreatedAt()));
        canvas.drawText("Date    : " + dateStr, 10, y, paint);
        y += 20;
        canvas.drawText("Cashier : " + sale.getSoldByName(), 10, y, paint);
        y += 20;

        // Divider
        canvas.drawText("---------------------------------------------------------", 10, y, paint);
        y += 20;

        // Headers
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("Item", 10, y, paint);
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("Total", PAGE_WIDTH - 10, y, paint);
        y += 20;
        paint.setTextAlign(Paint.Align.LEFT);

        // Item
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        // wrap name if long
        String name = sale.getProductName();
        if (name.length() > 25) name = name.substring(0, 25) + "...";
        canvas.drawText(name, 10, y, paint);
        y += 15;
        
        paint.setTextSize(10f);
        canvas.drawText(sale.getQuantity() + " x ₹" + String.format("%.2f", sale.getPricePerUnit()), 20, y, paint);
        paint.setTextSize(12f);
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("₹" + String.format("%.2f", sale.getTotalPrice()), PAGE_WIDTH - 10, y, paint);
        y += 20;
        paint.setTextAlign(Paint.Align.LEFT);

        // Divider
        canvas.drawText("---------------------------------------------------------", 10, y, paint);
        y += 20;

        // Totals
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("Total Amount", 10, y, paint);
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("₹" + String.format("%.2f", sale.getTotalPrice()), PAGE_WIDTH - 10, y, paint);
        y += 20;
        paint.setTextAlign(Paint.Align.LEFT);

        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        canvas.drawText("Payment Method", 10, y, paint);
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(sale.getPaymentMethod(), PAGE_WIDTH - 10, y, paint);
        y += 30;

        // Footer
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Thank you for your business!", xCenter, y, paint);
        
        pdfDocument.finishPage(page);

        // Save
        File pdfFile = new File(ctx.getCacheDir(), "receipt_" + sale.getInvoiceNumber() + ".pdf");
        try {
            pdfDocument.writeTo(new FileOutputStream(pdfFile));
            pdfDocument.close();
            openPdf(ctx, pdfFile);
        } catch (IOException e) {
            Toast.makeText(ctx, "Error generating receipt", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private static void openPdf(Context ctx, File file) {
        Uri uri = FileProvider.getUriForFile(ctx, ctx.getPackageName() + ".fileprovider", file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            ctx.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(ctx, "No PDF viewer found", Toast.LENGTH_SHORT).show();
        }
    }
}
