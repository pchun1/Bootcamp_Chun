package org.example.restaurant;

import org.example.order.Order;

public class Table {

    private int tableNumber;
    private int capacity;
    private int guestCount;
    private Order activeOrder;

    public Table(int tableNumber, int capacity) {
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.guestCount = 0;
        this.activeOrder = null;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getGuestCount() {
        return guestCount;
    }

    public Order getActiveOrder() {
        return activeOrder;
    }

    public boolean isOccupied() {
        return activeOrder != null;
    }

    // Checks availability and whether the party fits at the table.
    public boolean canSeat(int guestCount) {
        return !isOccupied()
                && guestCount > 0
                && guestCount <= capacity;
    }

    // Opens a new dine-in order after validating seating.
    public void openTable(int guestCount) {

        if (!canSeat(guestCount)) {
            throw new IllegalArgumentException(
                    "Unable to seat guests at this table."
            );
        }

        this.guestCount = guestCount;
        this.activeOrder = new Order("Dine-In");
    }

    // Resets the table after checkout or cancellation.
    public void clearTable() {
        this.guestCount = 0;
        this.activeOrder = null;
    }
}