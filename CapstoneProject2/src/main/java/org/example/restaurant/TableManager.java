package org.example.restaurant;

import java.util.ArrayList;

public class TableManager {

    private ArrayList<Table> tables;

    public TableManager() {
        this.tables = new ArrayList<>();
        initializeTables();
    }

    // Creates the restaurant's ten tables with assigned capacities.
    private void initializeTables() {

        for (int i = 1; i <= 10; i++) {

            int capacity;

            if (i <= 4) {
                capacity = 2;
            } else if (i <= 8) {
                capacity = 4;
            } else {
                capacity = 6;
            }

            tables.add(new Table(i, capacity));
        }
    }

    public ArrayList<Table> getTables() {
        return tables;
    }

    // Searches for a table by its assigned number.
    public Table findTable(int tableNumber) {

        for (Table table : tables) {
            if (table.getTableNumber() == tableNumber) {
                return table;
            }
        }

        return null;
    }

    // Collects all tables without active orders.
    public ArrayList<Table> getAvailableTables() {

        ArrayList<Table> availableTables = new ArrayList<>();

        for (Table table : tables) {
            if (!table.isOccupied()) {
                availableTables.add(table);
            }
        }

        return availableTables;
    }

    // Collects all tables currently serving guests.
    public ArrayList<Table> getOccupiedTables() {

        ArrayList<Table> occupiedTables = new ArrayList<>();

        for (Table table : tables) {
            if (table.isOccupied()) {
                occupiedTables.add(table);
            }
        }

        return occupiedTables;
    }
}