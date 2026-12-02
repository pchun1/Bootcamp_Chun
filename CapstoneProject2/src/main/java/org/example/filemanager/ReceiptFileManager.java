package org.example.filemanager;

import org.example.order.Order;
import org.example.order.OrderItem;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReceiptFileManager {

    private static final String RECEIPT_DIRECTORY = "receipts";

    // Builds an itemized receipt from the completed order.
    public String formatReceipt(Order order) {

        StringBuilder receipt = new StringBuilder();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a");

        receipt.append("========================================\n");
        receipt.append("          ONGI Korean BBQ House\n");
        receipt.append("========================================\n");
        receipt.append("Order ID: ").append(order.getOrderId()).append("\n");
        receipt.append("Date: ").append(order.getOrderDate()
                .format(formatter)).append("\n");
        receipt.append("Order Type: ").append(order.getOrderType()).append("\n");
        receipt.append("----------------------------------------\n");

        for (OrderItem item : order.getItems()) {

            receipt.append(item.getItem().getDescription()).append("\n");

            receipt.append(String.format(
                    "  Qty: %d | Unit: $%.2f | Total: $%.2f%n",
                    item.getQuantity(),
                    item.getItem().calculatePrice(),
                    item.calculateSubtotal()
            ));

            receipt.append("----------------------------------------\n");
        }

        receipt.append(String.format(
                "TOTAL: $%.2f%n", order.calculateTotal()
        ));

        receipt.append("========================================\n");
        receipt.append("       Thank you for dining with us!\n");
        receipt.append("========================================\n");

        return receipt.toString();
    }

    // Creates the receipt directory and saves a timestamped receipt.
    public void saveReceipt(Order order) throws IOException {

        File directory = new File(RECEIPT_DIRECTORY);

        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("Unable to create receipt directory.");
        }

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

        String timestamp = LocalDateTime.now().format(formatter);

        File file = new File(directory, timestamp + ".txt");

        // Prevents receipts from being overwritten.
        int counter = 1;

        while (file.exists()) {
            file = new File(directory,
                    timestamp + "-" + counter + ".txt");
            counter++;
        }

        try (FileWriter writer = new FileWriter(file)) {
            writer.write(formatReceipt(order));
        }

        System.out.println("Receipt saved: " + file.getPath());
    }
}