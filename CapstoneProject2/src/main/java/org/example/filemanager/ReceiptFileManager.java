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

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a");

    private static final DateTimeFormatter FILE_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private static final String DIVIDER = "=".repeat(48);
    private static final String SEPARATOR = "-".repeat(48);

    // Builds an itemized receipt with discounts and payment details.
    public String formatReceipt(Order order) {

        StringBuilder receipt = new StringBuilder();

        receipt.append(DIVIDER).append("\n");
        receipt.append(center("O N G I")).append("\n");
        receipt.append(center("온기")).append("\n");
        receipt.append(center("Korean BBQ House")).append("\n");
        receipt.append(DIVIDER).append("\n\n");

        receipt.append("Order ID: ")
                .append(order.getOrderId()).append("\n");

        receipt.append("Order Type: ")
                .append(order.getOrderType()).append("\n");

        receipt.append("Opened: ")
                .append(order.getOrderDate().format(DISPLAY_FORMAT))
                .append("\n");

        if (order.isCompleted()) {

            receipt.append("Completed: ")
                    .append(order.getCompletedDate()
                            .format(DISPLAY_FORMAT))
                    .append("\n");

            receipt.append("Served by: ")
                    .append(order.getCompletedBy()).append("\n");
        }

        receipt.append("\n").append(SEPARATOR).append("\n");

        int itemNumber = 1;

        for (OrderItem item : order.getItems()) {

            receipt.append(String.format("%02d. ", itemNumber));
            receipt.append(item.getItem().getDescription())
                    .append("\n");

            receipt.append(String.format(
                    "  Qty: %d | Unit: $%.2f%n",
                    item.getQuantity(),
                    item.getItem().calculatePrice()
            ));

            receipt.append(String.format(
                    "  Item total: $%.2f%n",
                    item.calculateSubtotal()
            ));

            receipt.append(SEPARATOR).append("\n");

            itemNumber++;
        }

        receipt.append(String.format(
                "Subtotal:               $%10.2f%n",
                order.calculateSubtotal()
        ));

        if (order.hasDiscount()) {

            receipt.append(String.format(
                    "Discount:              -$%10.2f%n",
                    order.calculateDiscount()
            ));

            receipt.append("Discount type: ")
                    .append(order.getDiscountType());

            if (order.getDiscountType().equals("Percentage")) {

                receipt.append(String.format(
                        " (%.2f%%)", order.getDiscountValue()));
            }

            receipt.append("\n");

            receipt.append("Reason: ")
                    .append(order.getDiscountReason()).append("\n");

            receipt.append("Approved by: ")
                    .append(order.getDiscountApprovedBy()).append("\n");
        }

        receipt.append(SEPARATOR).append("\n");

        receipt.append(String.format(
                "TOTAL:                  $%10.2f%n",
                order.calculateTotal()
        ));

        if (order.isCompleted()) {

            receipt.append("Payment: ")
                    .append(order.getPaymentMethod()).append("\n");

            receipt.append("Status: PAID\n");

        } else {

            receipt.append("Status: UNPAID\n");
        }

        receipt.append("\n").append(DIVIDER).append("\n");

        receipt.append(center("Thank you for dining with us!"))
                .append("\n");

        receipt.append(center("감사합니다")).append("\n");

        receipt.append(DIVIDER).append("\n");

        return receipt.toString();
    }

    // Saves completed transactions without overwriting existing receipts.
    public void saveReceipt(Order order) throws IOException {

        if (!order.isCompleted()) {

            throw new IllegalStateException(
                    "Only completed orders can be saved.");
        }

        File directory = new File(RECEIPT_DIRECTORY);

        if (!directory.exists() && !directory.mkdirs()) {

            throw new IOException(
                    "Unable to create receipt directory.");
        }

        String timestamp = LocalDateTime.now().format(FILE_FORMAT);

        File file = new File(directory, timestamp + ".txt");

        int counter = 1;

        while (file.exists()) {

            file = new File(directory,
                    timestamp + "-" + counter + ".txt");

            counter++;
        }

        try (FileWriter writer = new FileWriter(
                file, java.nio.charset.StandardCharsets.UTF_8)) {

            writer.write(formatReceipt(order));
        }

        System.out.println("Receipt saved: " + file.getPath());
    }

    // Accounts for Korean character width in receipt alignment.
    private String center(String text) {

        int displayWidth = 0;

        for (char character : text.toCharArray()) {

            if (character >= '\uAC00' && character <= '\uD7A3') {

                displayWidth += 2;

            } else {

                displayWidth++;
            }
        }

        int padding = Math.max(0, (48 - displayWidth) / 2);

        return " ".repeat(padding) + text;
    }
}