package org.example.order;

import org.example.product.MenuItem;
import org.example.user.User;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class Order {

    private String orderId;
    private LocalDateTime orderDate;
    private String orderType;
    private ArrayList<OrderItem> items;

    private double discountValue;
    private String discountType;
    private String discountReason;
    private String discountApprovedBy;

    private String paymentMethod;
    private String completedBy;
    private LocalDateTime completedDate;
    private boolean completed;

    public Order(String orderType) {

        this.orderDate = LocalDateTime.now();
        this.orderType = orderType;
        this.items = new ArrayList<>();

        this.discountValue = 0;
        this.discountType = "None";
        this.discountReason = "";
        this.discountApprovedBy = "";

        this.paymentMethod = "";
        this.completedBy = "";
        this.completedDate = null;
        this.completed = false;

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

        this.orderId = orderDate.format(formatter);
    }

    public String getOrderId() {
        return orderId;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public String getOrderType() {
        return orderType;
    }

    public ArrayList<OrderItem> getItems() {
        return new ArrayList<>(items);
    }

    public double getDiscountValue() {
        return discountValue;
    }

    public String getDiscountType() {
        return discountType;
    }

    public String getDiscountReason() {
        return discountReason;
    }

    public String getDiscountApprovedBy() {
        return discountApprovedBy;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getCompletedBy() {
        return completedBy;
    }

    public LocalDateTime getCompletedDate() {
        return completedDate;
    }

    public boolean isCompleted() {
        return completed;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public boolean hasDiscount() {
        return discountValue > 0;
    }

    public void addItem(MenuItem item, int quantity) {

        ensureActive();

        items.add(new OrderItem(item, quantity));
    }

    public void removeItem(int index) {

        ensureActive();

        items.remove(index);
    }

    public void updateQuantity(int index, int quantity) {

        ensureActive();

        items.get(index).setQuantity(quantity);
    }

    // Calculates the order total before discounts.
    public double calculateSubtotal() {

        double subtotal = 0;

        for (OrderItem item : items) {
            subtotal += item.calculateSubtotal();
        }

        return roundCurrency(subtotal);
    }

    // Requires manager authorization and validates the discount.
    public void applyDiscount(String type, double value,
                              String reason, User manager) {

        ensureActive();
        ensureManager(manager);

        if (isEmpty()) {
            throw new IllegalStateException(
                    "Cannot discount an empty order.");
        }

        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(
                    "Invalid discount value.");
        }

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException(
                    "A discount reason is required.");
        }

        if ("Percentage".equalsIgnoreCase(type)) {

            if (value > 100) {
                throw new IllegalArgumentException(
                        "Percentage cannot exceed 100.");
            }

            discountType = "Percentage";

        } else if ("Fixed".equalsIgnoreCase(type)) {

            if (value > calculateSubtotal()) {
                throw new IllegalArgumentException(
                        "Discount cannot exceed the subtotal.");
            }

            discountType = "Fixed";

        } else {

            throw new IllegalArgumentException(
                    "Invalid discount type.");
        }

        this.discountValue = value;
        this.discountReason = reason;
        this.discountApprovedBy = manager.getUsername();
    }

    public void removeDiscount(User manager) {

        ensureActive();
        ensureManager(manager);

        discountValue = 0;
        discountType = "None";
        discountReason = "";
        discountApprovedBy = "";
    }

    // Recalculates the discount when order contents change.
    public double calculateDiscount() {

        double subtotal = calculateSubtotal();
        double discount = 0;

        if (discountType.equals("Percentage")) {

            discount = subtotal * (discountValue / 100);

        } else if (discountType.equals("Fixed")) {

            discount = discountValue;
        }

        return roundCurrency(Math.min(discount, subtotal));
    }

    public double calculateTotal() {

        return roundCurrency(
                calculateSubtotal() - calculateDiscount());
    }

    // Records payment information after a successful checkout.
    public void completeOrder(String paymentMethod, User user) {

        ensureActive();

        if (isEmpty()) {
            throw new IllegalStateException(
                    "Cannot complete an empty order.");
        }

        if (user == null) {
            throw new IllegalArgumentException(
                    "An authenticated user is required.");
        }

        if (!"Cash".equals(paymentMethod)
                && !"Card".equals(paymentMethod)) {

            throw new IllegalArgumentException(
                    "Invalid payment method.");
        }

        this.paymentMethod = paymentMethod;
        this.completedBy = user.getUsername();
        this.completedDate = LocalDateTime.now();
        this.completed = true;
    }

    private void ensureActive() {

        if (completed) {
            throw new IllegalStateException(
                    "Completed orders cannot be modified.");
        }
    }

    private void ensureManager(User user) {

        if (user == null || !user.isManager()) {

            throw new SecurityException(
                    "Manager authorization is required.");
        }
    }

    private double roundCurrency(double amount) {

        return Math.round(amount * 100.0) / 100.0;
    }
}