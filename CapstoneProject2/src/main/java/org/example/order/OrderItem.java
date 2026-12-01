package org.example.order;

import org.example.product.MenuItem;

public class OrderItem {

    private MenuItem item;
    private int quantity;

    public OrderItem(MenuItem item, int quantity) {
        this.item = item;
        setQuantity(quantity);
    }

    public MenuItem getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        this.quantity = quantity;
    }

    // Calculates the total cost of this product based on quantity.
    public double calculateSubtotal() {
        return item.calculatePrice() * quantity;
    }
}