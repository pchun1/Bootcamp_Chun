package org.example.order;

import org.example.product.MenuItem;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class Order {

    private String orderId;
    private LocalDateTime orderDate;
    private String orderType;
    private ArrayList<OrderItem> items;

    public Order(String orderType) {
        this.orderDate = LocalDateTime.now();
        this.orderType = orderType;
        this.items = new ArrayList<>();

        // Generates an order identifier using the creation timestamp.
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
        return items;
    }

    public void addItem(MenuItem item, int quantity) {
        items.add(new OrderItem(item, quantity));
    }

    public void removeItem(int index) {
        items.remove(index);
    }

    public void updateQuantity(int index, int quantity) {
        items.get(index).setQuantity(quantity);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    // Combines the subtotals of all products in the order.
    public double calculateTotal() {

        double total = 0;

        for (OrderItem item : items) {
            total += item.calculateSubtotal();
        }

        return total;
    }
}