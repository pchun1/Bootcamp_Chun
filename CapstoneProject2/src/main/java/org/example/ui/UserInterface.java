package org.example.ui;

import org.example.filemanager.ReceiptFileManager;
import org.example.order.Order;
import org.example.order.OrderItem;
import org.example.product.*;
import org.example.restaurant.Menu;
import org.example.restaurant.Table;
import org.example.restaurant.TableManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class UserInterface {

    private Scanner scanner;
    private TableManager tableManager;
    private Menu menu;
    private ReceiptFileManager receiptFileManager;

    // ONGI terminal color palette.
    private static final String RESET = "\u001B[0m";
    private static final String GOLD = "\u001B[38;2;223;189;140m";
    private static final String IVORY = "\u001B[38;2;233;227;216m";
    private static final String SAGE = "\u001B[38;2;145;180;154m";
    private static final String TERRACOTTA = "\u001B[38;2;216;139;118m";
    private static final String MUTED = "\u001B[38;2;169;164;156m";

    private static final int WIDTH = 48;
    private static final String DIVIDER = "─".repeat(WIDTH);

    public UserInterface() {
        this.scanner = new Scanner(System.in);
        this.tableManager = new TableManager();
        this.menu = new Menu();
        this.receiptFileManager = new ReceiptFileManager();
    }

    public void displayHomeMenu() {

        boolean running = true;

        while (running) {

            printHeader("EMPLOYEE TERMINAL");

            printOption(1, "Dine-in");
            printOption(2, "Takeout");
            printOption(3, "Restaurant status");

            System.out.println();

            printOption(0, "Exit");

            System.out.println();
            printDivider();

            int choice = readInt("ONGI › ", 0, 3);

            switch (choice) {
                case 1 -> selectTable();
                case 2 -> startTakeout();
                case 3 -> displayTables();
                case 0 -> running = false;
            }
        }

        System.out.println();
        printDivider();
        System.out.println(GOLD
                + center("Thank you. See you again.")
                + RESET);
        System.out.println(MUTED
                + center("ONGI terminal closed.")
                + RESET);
        printDivider();
    }

    private void displayTables() {

        printHeader("RESTAURANT STATUS");

        System.out.println(MUTED
                + center("10 tables · 36 seats")
                + RESET);

        System.out.println();

        for (Table table : tableManager.getTables()) {

            System.out.printf(GOLD + "  T%02d" + RESET,
                    table.getTableNumber());

            System.out.printf(IVORY + "   %d seats   " + RESET,
                    table.getCapacity());

            if (table.isOccupied()) {

                System.out.printf(
                        GOLD + "Occupied" + RESET
                                + MUTED + " (%d guests)" + RESET
                                + "  $%.2f%n",
                        table.getGuestCount(),
                        table.getActiveOrder().calculateTotal()
                );

            } else {
                System.out.println(SAGE + "Available" + RESET);
            }
        }

        System.out.println();
        printDivider();

        System.out.printf(
                SAGE + "  %d available" + RESET
                        + GOLD + "       %d occupied%n" + RESET,
                tableManager.getAvailableTables().size(),
                tableManager.getOccupiedTables().size()
        );

        printDivider();
    }

    // Resumes an existing order or opens a new table.
    private void selectTable() {

        displayTables();

        int tableNumber = readInt(
                "Select table (0 to return) › ", 0, 10);

        if (tableNumber == 0) {
            return;
        }

        Table table = tableManager.findTable(tableNumber);

        if (!table.isOccupied()) {

            int guests = readInt(
                    "Number of guests › ", 1, table.getCapacity());

            table.openTable(guests);

            printSuccess("Table opened successfully.");
        }

        manageOrder(table.getActiveOrder(), table);
    }

    private void startTakeout() {

        Order order = new Order("Takeout");

        manageOrder(order, null);
    }

    // Repeats the prompt until a valid number is entered.
    private int readInt(String prompt, int min, int max) {

        while (true) {

            System.out.print(GOLD + "  " + prompt + RESET);

            String input = scanner.nextLine().trim();

            try {
                int number = Integer.parseInt(input);

                if (number >= min && number <= max) {
                    return number;
                }

            } catch (NumberFormatException e) {
                // Invalid input returns to the prompt.
            }

            printError("Please enter a number between "
                    + min + " and " + max + ".");
        }
    }

    // Centers text and accounts for wider Korean characters.
    private String center(String text) {

        int displayWidth = 0;

        for (char character : text.toCharArray()) {

            if (character >= '\uAC00' && character <= '\uD7A3') {
                displayWidth += 2;
            } else {
                displayWidth++;
            }
        }

        int padding = Math.max(0,
                (WIDTH - displayWidth) / 2);

        return " ".repeat(padding) + text;
    }

    // Shared branding and layout for each screen.
    private void printHeader(String title) {

        System.out.println();

        printDivider();

        System.out.println();
        System.out.println(GOLD + center("O N G I") + RESET);
        System.out.println(GOLD + center("온기") + RESET);
        System.out.println(IVORY
                + center("Korean BBQ House") + RESET);
        System.out.println();

        printDivider();

        System.out.println();
        System.out.println(MUTED + center(title) + RESET);
        System.out.println();
    }

    private void printDivider() {
        System.out.println(GOLD + DIVIDER + RESET);
    }

    // Keeps menu numbers and labels consistently aligned.
    private void printOption(int number, String label) {

        System.out.printf(
                GOLD + "             %02d" + RESET
                        + IVORY + "    %s%n" + RESET,
                number, label
        );
    }

    private void printSuccess(String message) {
        System.out.println(SAGE + "  " + message + RESET);
    }

    private void printError(String message) {
        System.out.println(TERRACOTTA + "  " + message + RESET);
    }

    // Temporary placeholder for order navigation.
    private void manageOrder(Order order, Table table) {

        printSuccess("Order opened: " + order.getOrderId());
    }
}