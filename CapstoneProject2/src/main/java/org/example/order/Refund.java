package org.example.order;

import org.example.user.User;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Refund {

    private final String refundId;
    private final String orderId;
    private final LocalDateTime refundDate;
    private final double amount;
    private final String reason;
    private final String approvedBy;
    private final String processedBy;
    private final String paymentMethod;

    public Refund(Order order, double amount,
                  String reason, User manager, User employee) {

        if (manager == null || !manager.isManager()) {

            throw new SecurityException(
                    "Manager authorization is required.");
        }

        if (employee == null) {

            throw new IllegalArgumentException(
                    "An authenticated employee is required.");
        }

        if (order == null || !order.isCompleted()) {

            throw new IllegalArgumentException(
                    "Only completed orders can be refunded.");
        }

        if (!Double.isFinite(amount)
                || amount <= 0
                || amount > order.calculateTotal()) {

            throw new IllegalArgumentException(
                    "Invalid refund amount.");
        }

        if (reason == null || reason.isBlank()) {

            throw new IllegalArgumentException(
                    "A refund reason is required.");
        }

        this.amount = Math.round(amount * 100.0) / 100.0;

        if (this.amount <= 0) {

            throw new IllegalArgumentException(
                    "Refund must be at least one cent.");
        }

        this.orderId = order.getOrderId();
        this.refundDate = LocalDateTime.now();
        this.reason = reason.trim();
        this.approvedBy = manager.getUsername();
        this.processedBy = employee.getUsername();
        this.paymentMethod = order.getPaymentMethod();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

        this.refundId = "R-" + refundDate.format(formatter)
                + "-" + UUID.randomUUID().toString();
    }

    public String getRefundId() {
        return refundId;
    }

    public String getOrderId() {
        return orderId;
    }

    public LocalDateTime getRefundDate() {
        return refundDate;
    }

    public double getAmount() {
        return amount;
    }

    public String getReason() {
        return reason;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public String getProcessedBy() {
        return processedBy;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }
}