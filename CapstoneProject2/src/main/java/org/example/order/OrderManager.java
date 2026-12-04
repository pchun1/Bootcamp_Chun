package org.example.order;

import org.example.user.User;

import java.util.ArrayList;

public class OrderManager {

    private final ArrayList<Order> pendingTakeoutOrders;
    private final ArrayList<Order> completedOrders;
    private final ArrayList<Refund> refunds;

    public OrderManager() {

        this.pendingTakeoutOrders = new ArrayList<>();
        this.completedOrders = new ArrayList<>();
        this.refunds = new ArrayList<>();
    }

    public Order createTakeoutOrder() {

        Order order = new Order("Takeout");

        pendingTakeoutOrders.add(order);

        return order;
    }

    public ArrayList<Order> getPendingTakeoutOrders() {

        return new ArrayList<>(pendingTakeoutOrders);
    }

    public ArrayList<Order> getCompletedOrders() {

        return new ArrayList<>(completedOrders);
    }

    public ArrayList<Refund> getRefunds() {

        return new ArrayList<>(refunds);
    }

    public Order findPendingOrder(String orderId) {

        for (Order order : pendingTakeoutOrders) {

            if (order.getOrderId().equals(orderId)) {
                return order;
            }
        }

        return null;
    }

    public Order findCompletedOrder(String orderId) {

        for (Order order : completedOrders) {

            if (order.getOrderId().equals(orderId)) {
                return order;
            }
        }

        return null;
    }

    public boolean cancelTakeoutOrder(Order order) {

        if (order == null || order.isCompleted()) {
            return false;
        }

        return pendingTakeoutOrders.remove(order);
    }

    // Archives completed transactions after successful receipt saving.
    public void archiveOrder(Order order) {

        if (order == null || !order.isCompleted()) {

            throw new IllegalStateException(
                    "Only completed orders can be archived.");
        }

        if (!completedOrders.contains(order)) {
            completedOrders.add(order);
        }

        pendingTakeoutOrders.remove(order);
    }

    public boolean hasPendingTakeoutOrders() {

        return !pendingTakeoutOrders.isEmpty();
    }

    // Retrieves all refunds associated with a specific transaction.
    public ArrayList<Refund> getRefundsForOrder(String orderId) {

        ArrayList<Refund> orderRefunds = new ArrayList<>();

        for (Refund refund : refunds) {

            if (refund.getOrderId().equals(orderId)) {

                orderRefunds.add(refund);
            }
        }

        return orderRefunds;
    }

    public double calculateRefundedAmount(String orderId) {

        double total = 0;

        for (Refund refund : getRefundsForOrder(orderId)) {

            total += refund.getAmount();
        }

        return roundCurrency(total);
    }

    // Prevents refunds from exceeding the original amount paid.
    public double calculateRefundableAmount(Order order) {

        if (order == null || !order.isCompleted()
                || !completedOrders.contains(order)) {

            return 0;
        }

        double remaining = order.calculateTotal()
                - calculateRefundedAmount(order.getOrderId());

        return roundCurrency(Math.max(0, remaining));
    }

    public boolean isFullyRefunded(Order order) {

        return order != null
                && completedOrders.contains(order)
                && calculateRefundableAmount(order) == 0;
    }

    // Validates and prepares a refund before saving its record.
    public Refund createRefund(Order order, double amount,
                               String reason, User manager,
                               User employee) {

        if (manager == null || !manager.isManager()) {

            throw new SecurityException(
                    "Manager authorization is required.");
        }

        if (order == null || !completedOrders.contains(order)) {

            throw new IllegalArgumentException(
                    "Completed transaction not found.");
        }

        if (!Double.isFinite(amount) || amount <= 0) {

            throw new IllegalArgumentException(
                    "Invalid refund amount.");
        }

        double remaining = calculateRefundableAmount(order);
        double roundedAmount = roundCurrency(amount);

        if (roundedAmount <= 0 || roundedAmount > remaining) {

            throw new IllegalArgumentException(
                    "Refund exceeds the remaining refundable amount.");
        }

        return new Refund(
                order, roundedAmount, reason, manager, employee);
    }

    // Records a refund after successful file persistence.
    public void recordRefund(Refund refund) {

        if (refund == null) {

            throw new IllegalArgumentException(
                    "Refund cannot be null.");
        }

        for (Refund existing : refunds) {

            if (existing.getRefundId().equals(refund.getRefundId())) {

                throw new IllegalStateException(
                        "Refund has already been recorded.");
            }
        }

        Order order = findCompletedOrder(refund.getOrderId());

        if (order == null) {

            throw new IllegalArgumentException(
                    "Original transaction not found.");
        }

        if (refund.getAmount() > calculateRefundableAmount(order)) {

            throw new IllegalArgumentException(
                    "Refund exceeds the remaining refundable amount.");
        }

        refunds.add(refund);
    }

    private double roundCurrency(double amount) {

        return Math.round(amount * 100.0) / 100.0;
    }
}