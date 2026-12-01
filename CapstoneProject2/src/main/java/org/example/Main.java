package org.example;

import org.example.restaurant.*;
import org.example.product.*;

public class Main {

    public static void main(String[] args) {

        TableManager tableManager = new TableManager();

        System.out.println("=== INITIAL RESTAURANT STATUS ===");
        displayTables(tableManager);

        Table table1 = tableManager.findTable(1);
        Table table5 = tableManager.findTable(5);

        table1.openTable(2);
        table5.openTable(4);

        // Adds products to two independent table orders.
        table1.getActiveOrder().addItem(
                new Side("Steamed Rice", 2.00), 2
        );

        table5.getActiveOrder().addItem(
                new GrillSet("Beef Grill Set", 45.00,
                        "JUNG", "Beef", "Table Grill"), 1
        );

        System.out.println("\n=== AFTER SEATING GUESTS ===");
        displayTables(tableManager);

        System.out.println("\n=== CAPACITY VALIDATION ===");
        System.out.println("Can Table 2 seat 5 guests? "
                + tableManager.findTable(2).canSeat(5));

        System.out.println("Can Table 1 seat new guests? "
                + table1.canSeat(1));

        table1.clearTable();

        System.out.println("\n=== AFTER CLEARING TABLE 1 ===");
        displayTables(tableManager);
    }

    // Displays table availability and active order totals.
    public static void displayTables(TableManager tableManager) {

        for (Table table : tableManager.getTables()) {

            System.out.printf("Table %02d | Capacity: %d | ",
                    table.getTableNumber(),
                    table.getCapacity());

            if (table.isOccupied()) {
                System.out.printf("Occupied | Guests: %d | Total: $%.2f%n",
                        table.getGuestCount(),
                        table.getActiveOrder().calculateTotal());
            } else {
                System.out.println("Available");
            }
        }

        System.out.println("Available tables: "
                + tableManager.getAvailableTables().size());

        System.out.println("Occupied tables: "
                + tableManager.getOccupiedTables().size());
    }
}