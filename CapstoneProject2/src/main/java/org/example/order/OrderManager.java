package org.example.order;

import java.util.ArrayList;

public class OrderManager {

    private final ArrayList<Order> pendingTakeoutOrders;
    private final ArrayList<Order> completedOrders;

    public OrderManager() {

        this.pendingTakeoutOrders = new ArrayList<>();
        this.completedOrders = new ArrayList<>();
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

    // Removes canceled takeout orders without affecting completed sales.
    public boolean cancelTakeoutOrder(Order order) {

        if (order == null || order.isCompleted()) {
            return false;
        }

        return pendingTakeoutOrders.remove(order);
    }

    // Archives a completed transaction after its receipt is saved.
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
}