package org.example.filemanager;

import org.example.order.Order;
import org.example.order.OrderItem;
import org.example.order.Refund;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.format.DateTimeFormatter;

public class ReceiptFileManager {

    private static final String RECEIPT_DIRECTORY = "receipts";
    private static final String REFUND_DIRECTORY = "receipts/refunds";

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a");

    private static final String DIVIDER = "=".repeat(48);
    private static final String SEPARATOR = "-".repeat(48);

    // Builds an itemized receipt with payment and discount details.
    public String formatReceipt(Order order) {

        StringBuilder receipt = new StringBuilder();

        appendHeader(receipt, "SALES RECEIPT");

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

    // Creates a separate refund receipt without modifying the original sale.
    public String formatRefund(Refund refund) {

        StringBuilder receipt = new StringBuilder();

        appendHeader(receipt, "REFUND RECEIPT");

        receipt.append("Refund ID:\n")
                .append(refund.getRefundId()).append("\n");

        receipt.append("Original Order ID:\n")
                .append(refund.getOrderId()).append("\n");

        receipt.append("Refund Date: ")
                .append(refund.getRefundDate().format(DISPLAY_FORMAT))
                .append("\n");

        receipt.append("\n").append(SEPARATOR).append("\n");

        receipt.append(String.format(
                "REFUND AMOUNT:          $%10.2f%n",
                refund.getAmount()
        ));

        receipt.append("Payment Method: ")
                .append(refund.getPaymentMethod()).append("\n");

        receipt.append("Reason: ")
                .append(refund.getReason()).append("\n");

        receipt.append(SEPARATOR).append("\n");

        receipt.append("Processed by: ")
                .append(refund.getProcessedBy()).append("\n");

        receipt.append("Approved by: ")
                .append(refund.getApprovedBy()).append("\n");

        receipt.append("Status: REFUND RECORDED\n");

        receipt.append("\n").append(DIVIDER).append("\n");

        receipt.append(center("Thank you for your understanding."))
                .append("\n");

        receipt.append(center("감사합니다")).append("\n");

        receipt.append(DIVIDER).append("\n");

        return receipt.toString();
    }

    public void saveReceipt(Order order) throws IOException {

        if (!order.isCompleted()) {

            throw new IllegalStateException(
                    "Only completed orders can be saved.");
        }

        saveFile(
                RECEIPT_DIRECTORY,
                order.getOrderId() + ".txt",
                formatReceipt(order)
        );
    }

    public void saveRefund(Refund refund) throws IOException {

        if (refund == null) {

            throw new IllegalArgumentException(
                    "Refund cannot be null.");
        }

        saveFile(
                REFUND_DIRECTORY,
                refund.getRefundId() + ".txt",
                formatRefund(refund)
        );
    }

    // Writes to a temporary file before publishing the final receipt.
    private void saveFile(String directoryName,
                          String fileName,
                          String contents) throws IOException {

        Path directory = Path.of(directoryName);

        Files.createDirectories(directory);

        Path destination = directory.resolve(fileName);

        // Allows safe retries without creating duplicate receipts.
        if (Files.exists(destination)) {

            String existing = Files.readString(
                    destination, StandardCharsets.UTF_8);

            if (existing.equals(contents)) {
                return;
            }

            throw new IOException(
                    "A different transaction file already exists.");
        }

        Path temporaryFile = Files.createTempFile(
                directory, "ongi-", ".tmp");

        try {

            Files.writeString(
                    temporaryFile,
                    contents,
                    StandardCharsets.UTF_8
            );

            Files.move(
                    temporaryFile,
                    destination,
                    StandardCopyOption.ATOMIC_MOVE
            );

        } finally {

            Files.deleteIfExists(temporaryFile);
        }

        System.out.println(
                "Transaction saved: " + destination);
    }

    // Reuses the same branding for sales and refund receipts.
    private void appendHeader(StringBuilder receipt, String title) {

        receipt.append(DIVIDER).append("\n");
        receipt.append(center("O N G I")).append("\n");
        receipt.append(center("온기")).append("\n");
        receipt.append(center("Korean BBQ House")).append("\n");
        receipt.append(DIVIDER).append("\n\n");
        receipt.append(center(title)).append("\n\n");
    }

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