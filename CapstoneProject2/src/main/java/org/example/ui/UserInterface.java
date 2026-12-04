package org.example.ui;

import org.example.filemanager.ReceiptFileManager;
import org.example.order.Order;
import org.example.order.OrderItem;
import org.example.product.*;
import org.example.restaurant.Menu;
import org.example.restaurant.Table;
import org.example.restaurant.TableManager;
import org.example.user.User;
import org.example.user.UserManager;
import org.example.order.OrderManager;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import java.io.IOException;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Scanner;
import org.example.order.Refund;

public class UserInterface {

    private Scanner scanner;
    private TableManager tableManager;
    private Menu menu;
    private ReceiptFileManager receiptFileManager;
    private UserManager userManager;
    private User currentUser;
    private OrderManager orderManager;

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
        this.userManager = new UserManager();
        this.currentUser = null;
        this.orderManager = new OrderManager();
    }

    public void displayHomeMenu() {

        boolean running = true;

        while (running) {

            if (currentUser == null && !login()) {
                break;
            }

            printHeader("EMPLOYEE TERMINAL");

            System.out.println(MUTED + center(
                    currentUser.getUsername() + " | "
                            + currentUser.getRole()) + RESET);

            System.out.println();

            printOption(1, "Dine-in");
            printOption(2, "Takeout");
            printOption(3, "Restaurant status");
            printOption(4, "Transaction history");

            System.out.println();

            printOption(5, "Log out");
            printOption(0, "Exit");

            System.out.println();
            printDivider();

            int choice = readInt("ONGI › ", 0, 5);

            switch (choice) {

                case 1 -> selectTable();

                case 2 -> startTakeout();

                case 3 -> {
                    displayTables();
                    readText("Press Enter to return...");
                }

                case 4 -> displayTransactionHistory();

                case 5 -> logout();

                case 0 -> {

                    if (confirmExit()) {
                        running = false;
                    }
                }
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

    private boolean confirmExit() {

        int activeTables =
                tableManager.getOccupiedTables().size();

        int pendingTakeout =
                orderManager.getPendingTakeoutOrders().size();

        if (activeTables > 0 || pendingTakeout > 0) {

            printHeader("ACTIVE ORDERS");

            printError("There are still unfinished orders.");

            System.out.println(IVORY
                    + "  Active tables: " + activeTables + RESET);

            System.out.println(IVORY
                    + "  Pending takeout: " + pendingTakeout + RESET);

            System.out.println();

            printError("Exiting will discard unsaved orders.");

            return readInt(
                    "Exit anyway? (1 Yes / 0 No) › ", 0, 1) == 1;
        }

        return true;
    }

    // Authentication

    private boolean login() {

        while (currentUser == null) {

            printHeader("EMPLOYEE LOGIN");

            System.out.println(MUTED
                    + center("Please sign in to continue.")
                    + RESET);

            System.out.println();

            String username = readText("Username (0 to exit) › ");

            if (username.equals("0")) {

                if (confirmExit()) {
                    return false;
                }

                continue;
            }

            String password = readPassword("Password");

            currentUser = userManager.login(username, password);

            if (currentUser == null) {

                printError("Invalid username or password.");

            } else {

                printSuccess("Welcome, "
                        + currentUser.getUsername() + ".");
            }
        }

        return true;
    }

    private void logout() {

        currentUser = null;

        printSuccess("Logged out successfully.");
    }

    // Returns the approving manager without changing the active session.
    private User requireManager(String action) {

        if (currentUser == null) {
            return null;
        }

        if (currentUser.isManager()) {
            return currentUser;
        }

        printHeader("MANAGER AUTHORIZATION");

        System.out.println(IVORY
                + "  Requested action: " + action + RESET);

        printError("Manager approval required.");

        String username = readText(
                "Manager username (0 to cancel) › ");

        if (username.equals("0")) {
            return null;
        }

        String password = readPassword("Manager password");

        User manager = userManager.authenticateManager(
                username, password);

        if (manager != null) {

            printSuccess("Authorized by "
                    + manager.getUsername() + ".");

        } else {

            printError("Manager authorization denied.");
        }

        return manager;
    }

    // Restaurant management

    private void displayTables() {

        printHeader("RESTAURANT STATUS");

        int totalSeats = 0;

        for (Table table : tableManager.getTables()) {
            totalSeats += table.getCapacity();
        }

        System.out.println(MUTED + center(
                tableManager.getTables().size()
                        + " tables · " + totalSeats + " seats")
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

    private void selectTable() {

        displayTables();

        int tableNumber = readInt(
                "Select table (0 to return) › ",
                0, tableManager.getTables().size());

        if (tableNumber == 0) {
            return;
        }

        Table table = tableManager.findTable(tableNumber);

        if (table == null) {

            printError("Table not found.");
            return;
        }

        if (!table.isOccupied()) {

            int guests = readInt(
                    "Number of guests (0 to return) › ",
                    0, table.getCapacity());

            if (guests == 0) {
                return;
            }

            table.openTable(guests);

            printSuccess("Table opened successfully.");
        }

        manageOrder(table.getActiveOrder(), table);
    }

    private void startTakeout() {

        while (true) {

            printHeader("TAKEOUT TERMINAL");

            printOption(1, "New takeout order");

            System.out.println();
            printDivider();

            ArrayList<Order> pending =
                    orderManager.getPendingTakeoutOrders();

            System.out.println(MUTED + center(
                    "PENDING ORDERS (" + pending.size() + ")")
                    + RESET);

            System.out.println();

            if (pending.isEmpty()) {

                System.out.println(MUTED
                        + center("No pending orders.")
                        + RESET);

            } else {

                for (int i = 0; i < pending.size(); i++) {

                    Order order = pending.get(i);

                    printPricedOption(
                            i + 2,
                            order.getOrderId(),
                            order.calculateTotal()
                    );

                    if (order.isCompleted()) {
                        printError("Receipt save pending.");
                    }
                }
            }

            System.out.println();
            printDivider();

            printOption(0, "Return");

            int choice = readInt(
                    "ONGI › ", 0, pending.size() + 1);

            if (choice == 0) {
                return;
            }

            if (choice == 1) {

                Order order = orderManager.createTakeoutOrder();

                manageOrder(order, null);

            } else {

                manageOrder(pending.get(choice - 2), null);
            }
        }
    }

    // Order management

    private void manageOrder(Order order, Table table) {

        boolean managing = true;

        while (managing) {

            String title = table == null
                    ? "TAKEOUT ORDER"
                    : String.format("TABLE %02d",
                    table.getTableNumber());

            printHeader(title);

            if (table != null) {

                System.out.println(MUTED + center(
                        table.getGuestCount() + " guests") + RESET);

                System.out.println();
            }

            displayOrderSummary(order);

            if (order.isCompleted()) {

                printError("Receipt save pending.");

                printOption(1, "Retry saving receipt");
                printOption(0, "Return");

                int retry = readInt("ONGI › ", 0, 1);

                if (retry == 0) {
                    return;
                }

                if (finalizeCheckout(order, table)) {
                    return;
                }

                continue;
            }

            printDivider();

            printOption(1, "Add grill set");
            printOption(2, "Add kitchen dish");
            printOption(3, "Add side");
            printOption(4, "Add drink");

            System.out.println();

            printOption(5, "Change quantity");
            printOption(6, "Remove item");

            System.out.println();

            printOption(7, "Checkout");
            printOption(8, "Apply discount [M]");
            printOption(9, "Remove discount [M]");

            System.out.println();

            printOption(10, "Cancel order");
            printOption(0, "Return");

            System.out.println();

            System.out.println(MUTED
                    + center("[M] Manager authorization")
                    + RESET);

            printDivider();

            int choice = readInt("ONGI › ", 0, 10);

            switch (choice) {

                case 1 -> selectProduct(
                        order, GrillSet.class, "GRILL SETS");

                case 2 -> selectProduct(
                        order, KitchenDish.class, "KITCHEN");

                case 3 -> selectProduct(
                        order, Side.class, "SIDES");

                case 4 -> selectProduct(
                        order, Drink.class, "DRINKS");

                case 5 -> changeQuantity(order);

                case 6 -> removeOrderItem(order);

                case 7 -> {

                    if (checkout(order, table)) {
                        managing = false;
                    }
                }

                case 8 -> applyDiscount(order);

                case 9 -> removeDiscount(order);

                case 10 -> {

                    if (cancelOrder(order, table)) {
                        managing = false;
                    }
                }

                case 0 -> {

                    printSuccess("Order retained.");

                    managing = false;
                }
            }
        }
    }

    private void displayOrderSummary(Order order) {

        System.out.println(MUTED + "  Order: "
                + order.getOrderId() + RESET);

        System.out.println();

        ArrayList<OrderItem> items = order.getItems();

        if (items.isEmpty()) {

            System.out.println(MUTED
                    + center("No items added yet.")
                    + RESET);

        } else {

            for (int i = 0; i < items.size(); i++) {

                OrderItem item = items.get(i);

                String[] description =
                        item.getItem().getDescription().split("\n");

                System.out.printf(
                        GOLD + "  %02d" + RESET
                                + IVORY + "  %s%n" + RESET,
                        i + 1, description[0]);

                for (int j = 1; j < description.length; j++) {

                    System.out.println(MUTED + "      "
                            + description[j].trim() + RESET);
                }

                System.out.printf(MUTED
                                + "      Qty: %d | $%.2f%n" + RESET,
                        item.getQuantity(),
                        item.calculateSubtotal());

                System.out.println();
            }
        }

        System.out.println();

        if (order.hasDiscount()) {

            System.out.printf(IVORY
                            + "  Subtotal:       $%.2f%n" + RESET,
                    order.calculateSubtotal());

            System.out.printf(SAGE
                            + "  Discount:      -$%.2f%n" + RESET,
                    order.calculateDiscount());

            System.out.println(MUTED
                    + "  Approved by: "
                    + order.getDiscountApprovedBy() + RESET);

            System.out.println(MUTED
                    + "  Reason: "
                    + order.getDiscountReason() + RESET);
        }

        System.out.printf(GOLD
                        + "  ORDER TOTAL:    $%.2f%n" + RESET,
                order.calculateTotal());

        System.out.println();
    }

    // Checkout and payment

    private boolean checkout(Order order, Table table) {

        if (order.isEmpty()) {

            printError("Cannot checkout an empty order.");
            return false;
        }

        printHeader("CHECKOUT");

        displayOrderSummary(order);

        printDivider();

        System.out.println(MUTED
                + center("Select payment method")
                + RESET);

        System.out.println();

        printOption(1, "Cash");
        printOption(2, "Card");
        printOption(0, "Return");

        int choice = readInt("Payment › ", 0, 2);

        if (choice == 0) {
            return false;
        }

        String paymentMethod = choice == 1 ? "Cash" : "Card";

        System.out.printf(GOLD
                        + "%n  Amount due: $%.2f%n" + RESET,
                order.calculateTotal());

        System.out.println(IVORY
                + "  Payment method: " + paymentMethod + RESET);

        System.out.println(MUTED
                + "  Demonstration payment only." + RESET);

        int confirm = readInt(
                "Confirm payment? (1 Yes / 0 No) › ", 0, 1);

        if (confirm == 0) {

            printError("Checkout canceled.");
            return false;
        }

        order.completeOrder(paymentMethod, currentUser);

        return finalizeCheckout(order, table);
    }

    // Releases the table only after the receipt is saved successfully.
    private boolean finalizeCheckout(Order order, Table table) {

        try {

            receiptFileManager.saveReceipt(order);

        } catch (IOException e) {

            printError("Unable to save receipt.");
            printError(e.getMessage());
            printError("Transaction retained. Retry saving.");

            readText("Press Enter to continue...");

            return false;
        }

        orderManager.archiveOrder(order);

        if (table != null) {
            table.clearTable();
        }

        printHeader("TRANSACTION COMPLETE");

        System.out.println(receiptFileManager.formatReceipt(order));

        printSuccess("Payment recorded successfully.");

        if (table != null) {

            printSuccess(String.format(
                    "Table %02d is now available.",
                    table.getTableNumber()));
        }

        readText("Press Enter to return...");

        return true;
    }

    // Transaction history and refunds

    private void displayTransactionHistory() {

        while (true) {

            printHeader("TRANSACTION HISTORY");

            ArrayList<Order> completedOrders =
                    orderManager.getCompletedOrders();

            if (completedOrders.isEmpty()) {

                System.out.println(MUTED
                        + center("No completed transactions.")
                        + RESET);

                readText("Press Enter to return...");

                return;
            }

            System.out.println(MUTED + center(
                    completedOrders.size()
                            + " completed transactions") + RESET);

            System.out.println();

            for (int i = 0; i < completedOrders.size(); i++) {

                Order order = completedOrders.get(i);

                printPricedOption(
                        i + 1,
                        order.getOrderId(),
                        order.calculateTotal()
                );

                System.out.println(MUTED
                        + "      " + order.getOrderType()
                        + " | " + order.getPaymentMethod()
                        + RESET);

                double refunded =
                        orderManager.calculateRefundedAmount(
                                order.getOrderId());

                if (refunded > 0) {

                    if (orderManager.isFullyRefunded(order)) {

                        System.out.println(TERRACOTTA
                                + "      FULLY REFUNDED" + RESET);

                    } else {

                        System.out.printf(TERRACOTTA
                                        + "      Refunded: $%.2f%n"
                                        + RESET,
                                refunded);
                    }

                } else {

                    System.out.println(SAGE
                            + "      PAID" + RESET);
                }

                System.out.println();
            }

            printDivider();

            printOption(0, "Return");

            int selection = readInt(
                    "Select transaction › ",
                    0, completedOrders.size());

            if (selection == 0) {
                return;
            }

            displayTransactionDetails(
                    completedOrders.get(selection - 1));
        }
    }

    private void displayTransactionDetails(Order order) {

        while (true) {

            printHeader("TRANSACTION DETAILS");

            System.out.println(
                    receiptFileManager.formatReceipt(order));

            double refunded =
                    orderManager.calculateRefundedAmount(
                            order.getOrderId());

            double remaining =
                    orderManager.calculateRefundableAmount(order);

            System.out.printf(IVORY
                            + "  Original payment: $%.2f%n"
                            + RESET,
                    order.calculateTotal());

            System.out.printf(TERRACOTTA
                            + "  Total refunded:   $%.2f%n"
                            + RESET,
                    refunded);

            System.out.printf(SAGE
                            + "  Refundable:       $%.2f%n"
                            + RESET,
                    remaining);

            System.out.println();

            printDivider();

            printOption(1, "Issue refund [M]");
            printOption(2, "View refund history");
            printOption(0, "Return");

            int choice = readInt("ONGI › ", 0, 2);

            switch (choice) {

                case 1 -> processRefund(order);

                case 2 -> displayRefundHistory(order);

                case 0 -> {
                    return;
                }
            }
        }
    }

    private void processRefund(Order order) {

        double remaining =
                orderManager.calculateRefundableAmount(order);

        if (remaining <= 0) {

            printError("No refundable balance remaining.");

            readText("Press Enter to return...");

            return;
        }

        User manager = requireManager("Issue refund");

        if (manager == null) {
            return;
        }

        printHeader("ISSUE REFUND");

        System.out.println(MUTED
                + "  Order: " + order.getOrderId() + RESET);

        System.out.printf(IVORY
                        + "  Original payment: $%.2f%n"
                        + RESET,
                order.calculateTotal());

        System.out.printf(SAGE
                        + "  Refundable: $%.2f%n"
                        + RESET,
                remaining);

        System.out.println();

        printOption(1, "Refund remaining balance");
        printOption(2, "Partial refund");
        printOption(0, "Return");

        int choice = readInt("Refund type › ", 0, 2);

        if (choice == 0) {
            return;
        }

        double amount;

        if (choice == 1) {

            amount = remaining;

        } else {

            amount = readDouble(
                    "Refund amount (0 to cancel) › ",
                    0, remaining);
        }

        amount = Math.round(amount * 100.0) / 100.0;

        if (amount <= 0) {
            return;
        }

        String reason = readText("Reason for refund › ");

        if (reason.isBlank()) {

            printError("A refund reason is required.");

            return;
        }

        printHeader("CONFIRM REFUND");

        System.out.printf(TERRACOTTA
                        + "  Refund amount: $%.2f%n"
                        + RESET,
                amount);

        System.out.println(IVORY
                + "  Payment method: "
                + order.getPaymentMethod() + RESET);

        System.out.println(IVORY
                + "  Reason: " + reason + RESET);

        System.out.println(MUTED
                + "  Approved by: "
                + manager.getUsername() + RESET);

        System.out.println(MUTED
                + "  Processed by: "
                + currentUser.getUsername() + RESET);

        System.out.println();

        printError("Demonstration refund only.");

        int confirm = readInt(
                "Confirm refund? (1 Yes / 0 No) › ",
                0, 1);

        if (confirm == 0) {

            printError("Refund canceled.");

            return;
        }

        try {

            Refund refund = orderManager.createRefund(
                    order, amount, reason,
                    manager, currentUser);

            receiptFileManager.saveRefund(refund);

            orderManager.recordRefund(refund);

            printHeader("REFUND COMPLETE");

            System.out.println(
                    receiptFileManager.formatRefund(refund));

            printSuccess("Refund recorded successfully.");

            System.out.printf(SAGE
                            + "  Remaining refundable: $%.2f%n"
                            + RESET,
                    orderManager.calculateRefundableAmount(order));

        } catch (IOException e) {

            printError("Unable to save refund record.");
            printError(e.getMessage());

        } catch (IllegalArgumentException
                 | IllegalStateException
                 | SecurityException e) {

            printError(e.getMessage());
        }

        readText("Press Enter to return...");
    }

    private void displayRefundHistory(Order order) {

        printHeader("REFUND HISTORY");

        ArrayList<Refund> refunds =
                orderManager.getRefundsForOrder(
                        order.getOrderId());

        if (refunds.isEmpty()) {

            System.out.println(MUTED
                    + center("No refunds recorded.")
                    + RESET);

        } else {

            for (Refund refund : refunds) {

                System.out.println(
                        receiptFileManager.formatRefund(refund));
            }

            System.out.printf(TERRACOTTA
                            + "  Total refunded: $%.2f%n"
                            + RESET,
                    orderManager.calculateRefundedAmount(
                            order.getOrderId()));
        }

        readText("Press Enter to return...");
    }

    // Manager-authorized discounts

    private void applyDiscount(Order order) {

        if (order.isEmpty()) {

            printError("Cannot discount an empty order.");
            return;
        }

        User manager = requireManager("Apply discount");

        if (manager == null) {
            return;
        }

        printHeader("APPLY DISCOUNT");

        displayOrderSummary(order);

        if (order.hasDiscount()) {

            printError("Existing discount will be replaced.");
        }

        printOption(1, "Percentage discount");
        printOption(2, "Fixed dollar discount");
        printOption(0, "Return");

        int choice = readInt("Discount type › ", 0, 2);

        if (choice == 0) {
            return;
        }

        String type;
        double value;

        if (choice == 1) {

            type = "Percentage";

            value = readDouble(
                    "Discount % (0 to cancel) › ", 0, 100);

        } else {

            type = "Fixed";

            value = readDouble(
                    "Discount $ (0 to cancel) › ",
                    0, order.calculateSubtotal());
        }

        if (value == 0) {
            return;
        }

        String reason = readText("Reason for discount › ");

        if (reason.isBlank()) {

            printError("A reason is required.");
            return;
        }

        try {

            order.applyDiscount(type, value, reason, manager);

            printSuccess("Discount applied successfully.");

            System.out.printf(SAGE
                            + "  New total: $%.2f%n" + RESET,
                    order.calculateTotal());

        } catch (IllegalArgumentException
                 | IllegalStateException
                 | SecurityException e) {

            printError(e.getMessage());
        }
    }

    private void removeDiscount(Order order) {

        if (!order.hasDiscount()) {

            printError("No discount has been applied.");
            return;
        }

        User manager = requireManager("Remove discount");

        if (manager == null) {
            return;
        }

        int confirm = readInt(
                "Remove discount? (1 Yes / 0 No) › ", 0, 1);

        if (confirm == 0) {
            return;
        }

        order.removeDiscount(manager);

        printSuccess("Discount removed.");
    }

    // Product selection

    private void selectProduct(Order order,
                               Class<? extends MenuItem> type,
                               String title) {

        printHeader(title);

        ArrayList<MenuItem> products =
                menu.getProductsByType(type);

        for (int i = 0; i < products.size(); i++) {

            MenuItem product = products.get(i);

            String name = product.getName();

            if (product instanceof GrillSet grillSet) {

                name = grillSet.getSize() + " - " + name;

            } else if (product instanceof Drink drink) {

                name += " (" + drink.getSize() + ")";
            }

            printPricedOption(i + 1, name,
                    product.calculatePrice());
        }

        System.out.println();

        printOption(0, "Return");

        printDivider();

        int selection = readInt(
                "Select product › ", 0, products.size());

        if (selection == 0) {
            return;
        }

        MenuItem product = menu.createProduct(
                products.get(selection - 1));

        if (product instanceof GrillSet grillSet) {

            customizeGrillSet(grillSet, order);

        } else if (product instanceof KitchenDish dish) {

            customizeKitchenDish(dish);
        }

        int quantity = readInt(
                "Quantity (0 to cancel) › ", 0, 99);

        if (quantity == 0) {

            printError("Item selection canceled.");
            return;
        }

        order.addItem(product, quantity);

        printSuccess(product.getName() + " added to order.");
    }

    // Grill customization

    private void customizeGrillSet(GrillSet grillSet, Order order) {

        if (order.getOrderType().equalsIgnoreCase("Dine-In")) {

            printHeader("GRILL PREPARATION");

            printOption(1, "Table grill");
            printOption(2, "Kitchen grill");

            int choice = readInt("Preparation › ", 1, 2);

            if (choice == 1) {

                grillSet.setPreparation("Table Grill");

            } else {

                grillSet.setPreparation("Kitchen Grill");
            }

        } else {

            grillSet.setPreparation("Kitchen Grill");
        }

        boolean customizing = true;

        while (customizing) {

            printHeader("CUSTOMIZE GRILL SET");

            System.out.println(IVORY + "  "
                    + grillSet.getDescription() + RESET);

            System.out.printf(GOLD
                            + "%n  Current price: $%.2f%n" + RESET,
                    grillSet.calculatePrice());

            System.out.println();
            printDivider();

            printOption(1, "Add meat");
            printOption(2, "Add vegetables");
            printOption(3, "Choose sauce");
            printOption(4, "Remove addition");
            printOption(5, "Remove sauce");

            System.out.println();

            printOption(0, "Finish customization");

            printDivider();

            int choice = readInt("ONGI › ", 0, 5);

            switch (choice) {

                case 1 -> addGrillSelection(
                        grillSet, menu.getMeats(),
                        "ADDITIONAL MEATS");

                case 2 -> addGrillSelection(
                        grillSet, menu.getVegetables(),
                        "GRILL VEGETABLES");

                case 3 -> selectSauce(grillSet);

                case 4 -> removeGrillAddition(grillSet);

                case 5 -> removeSauce(grillSet);

                case 0 -> customizing = false;
            }
        }
    }

    private void addGrillSelection(GrillSet grillSet,
                                   ArrayList<AddOn> selections,
                                   String title) {

        printHeader(title);

        for (int i = 0; i < selections.size(); i++) {

            AddOn addOn = selections.get(i);

            printPricedOption(i + 1, addOn.getName(),
                    addOn.calculatePrice(grillSet.getSize()));
        }

        System.out.println();

        printOption(0, "Return");

        int choice = readInt(
                "Select addition › ", 0, selections.size());

        if (choice == 0) {
            return;
        }

        AddOn selected = selections.get(choice - 1);

        AddOn regular = menu.createAddOn(selected, false);
        AddOn extra = menu.createAddOn(selected, true);

        System.out.println();

        printPricedOption(1, "Regular portion",
                regular.calculatePrice(grillSet.getSize()));

        printPricedOption(2, "Extra portion",
                extra.calculatePrice(grillSet.getSize()));

        printOption(0, "Return");

        int portion = readInt("Select portion › ", 0, 2);

        if (portion == 0) {
            return;
        }

        AddOn addOn = menu.createAddOn(selected, portion == 2);

        grillSet.addSelection(addOn);

        printSuccess(addOn.getName() + " added.");
    }

    private void selectSauce(GrillSet grillSet) {

        printHeader("HOUSE SAUCES");

        ArrayList<String> sauces = menu.getSauces();

        for (int i = 0; i < sauces.size(); i++) {

            printOption(i + 1, sauces.get(i));
        }

        System.out.println();

        printOption(0, "Return");

        int choice = readInt(
                "Select sauce › ", 0, sauces.size());

        if (choice == 0) {
            return;
        }

        String sauce = sauces.get(choice - 1);

        if (grillSet.addSauce(sauce)) {

            printSuccess(sauce + " added.");

        } else {

            printError("Sauce already selected.");
        }
    }

    private void removeGrillAddition(GrillSet grillSet) {

        ArrayList<AddOn> selections = grillSet.getAddOns();

        if (selections.isEmpty()) {

            printError("No additions to remove.");
            return;
        }

        printHeader("REMOVE ADDITION");

        for (int i = 0; i < selections.size(); i++) {

            AddOn addOn = selections.get(i);

            String name = addOn.getName();

            if (addOn.isExtraPortion()) {
                name += " (Extra)";
            }

            printPricedOption(i + 1, name,
                    addOn.calculatePrice(grillSet.getSize()));
        }

        printOption(0, "Return");

        int choice = readInt(
                "Remove addition › ", 0, selections.size());

        if (choice != 0) {

            grillSet.removeSelection(choice - 1);

            printSuccess("Addition removed.");
        }
    }

    private void removeSauce(GrillSet grillSet) {

        ArrayList<String> sauces = grillSet.getSauces();

        if (sauces.isEmpty()) {

            printError("No sauces to remove.");
            return;
        }

        printHeader("REMOVE SAUCE");

        for (int i = 0; i < sauces.size(); i++) {

            printOption(i + 1, sauces.get(i));
        }

        printOption(0, "Return");

        int choice = readInt(
                "Remove sauce › ", 0, sauces.size());

        if (choice != 0) {

            grillSet.removeSauce(choice - 1);

            printSuccess("Sauce removed.");
        }
    }

    // Kitchen customization

    private void customizeKitchenDish(KitchenDish dish) {

        boolean customizing = true;

        while (customizing) {

            printHeader("CUSTOMIZE KITCHEN DISH");

            System.out.println(IVORY + "  "
                    + dish.getDescription() + RESET);

            System.out.printf(GOLD
                            + "%n  Current price: $%.2f%n" + RESET,
                    dish.calculatePrice());

            System.out.println();
            printDivider();

            printOption(1, "Add topping");
            printOption(2, "Remove topping");

            System.out.println();

            printOption(0, "Finish customization");

            printDivider();

            int choice = readInt("ONGI › ", 0, 2);

            switch (choice) {

                case 1 -> addKitchenTopping(dish);

                case 2 -> removeKitchenTopping(dish);

                case 0 -> customizing = false;
            }
        }
    }

    private void addKitchenTopping(KitchenDish dish) {

        printHeader("KITCHEN TOPPINGS");

        ArrayList<AddOn> toppings = menu.getToppings();

        for (int i = 0; i < toppings.size(); i++) {

            AddOn topping = toppings.get(i);

            printPricedOption(i + 1, topping.getName(),
                    topping.calculatePrice("SO"));
        }

        printOption(0, "Return");

        int choice = readInt(
                "Select topping › ", 0, toppings.size());

        if (choice == 0) {
            return;
        }

        AddOn topping = menu.createAddOn(
                toppings.get(choice - 1), false);

        dish.addSelection(topping);

        printSuccess(topping.getName() + " added.");
    }

    private void removeKitchenTopping(KitchenDish dish) {

        ArrayList<AddOn> toppings = dish.getAddOns();

        if (toppings.isEmpty()) {

            printError("No toppings to remove.");
            return;
        }

        printHeader("REMOVE TOPPING");

        for (int i = 0; i < toppings.size(); i++) {

            AddOn topping = toppings.get(i);

            printPricedOption(i + 1, topping.getName(),
                    topping.calculatePrice("SO"));
        }

        printOption(0, "Return");

        int choice = readInt(
                "Remove topping › ", 0, toppings.size());

        if (choice != 0) {

            dish.removeSelection(choice - 1);

            printSuccess("Topping removed.");
        }
    }

    // Order editing

    private void changeQuantity(Order order) {

        if (order.isEmpty()) {

            printError("There are no items to modify.");
            return;
        }

        printHeader("CHANGE QUANTITY");

        displayOrderSummary(order);

        int selection = readInt(
                "Select item (0 to return) › ",
                0, order.getItems().size());

        if (selection == 0) {
            return;
        }

        int quantity = readInt(
                "New quantity (0 to return) › ", 0, 99);

        if (quantity == 0) {
            return;
        }

        order.updateQuantity(selection - 1, quantity);

        printSuccess("Quantity updated.");
    }

    private void removeOrderItem(Order order) {

        if (order.isEmpty()) {

            printError("There are no items to remove.");
            return;
        }

        printHeader("REMOVE ITEM");

        displayOrderSummary(order);

        int selection = readInt(
                "Select item (0 to return) › ",
                0, order.getItems().size());

        if (selection == 0) {
            return;
        }

        order.removeItem(selection - 1);

        printSuccess("Item removed from order.");
    }

    private boolean cancelOrder(Order order, Table table) {

        if (order.isCompleted()) {

            printError("Completed orders cannot be canceled.");
            return false;
        }

        printError("Canceling will discard the entire order.");

        int confirm = readInt(
                "Cancel order? (1 Yes / 0 No) › ", 0, 1);

        if (confirm == 0) {
            return false;
        }

        if (table != null) {

            table.clearTable();

        } else {

            if (!orderManager.cancelTakeoutOrder(order)) {

                printError("Unable to cancel order.");
                return false;
            }
        }

        printSuccess("Order canceled.");

        return true;
    }

    // Input validation

    private String readText(String prompt) {

        System.out.print(GOLD + "  " + prompt + RESET);

        return scanner.nextLine().trim();
    }

    private String readPassword(String prompt) {

        JPasswordField passwordField = new JPasswordField(20);

        int result = JOptionPane.showConfirmDialog(
                null,
                passwordField,
                "ONGI | " + prompt,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {

            passwordField.setText("");

            return "";
        }

        char[] password = passwordField.getPassword();
        String enteredPassword = new String(password);

        Arrays.fill(password, '\0');
        passwordField.setText("");

        return enteredPassword;
    }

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

    private double readDouble(String prompt,
                              double min, double max) {

        while (true) {

            System.out.print(GOLD + "  " + prompt + RESET);

            String input = scanner.nextLine().trim();

            try {

                double number = Double.parseDouble(input);

                if (Double.isFinite(number)
                        && number >= min && number <= max) {

                    return number;
                }

            } catch (NumberFormatException e) {
                // Invalid input returns to the prompt.
            }

            printError(String.format(
                    "Please enter a value between %.2f and %.2f.",
                    min, max));
        }
    }

    // Terminal styling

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

    private void printOption(int number, String label) {

        System.out.printf(
                GOLD + "             %02d" + RESET
                        + IVORY + "    %s%n" + RESET,
                number, label
        );
    }

    private void printPricedOption(int number,
                                   String label,
                                   double price) {

        System.out.printf(
                GOLD + "  %02d" + RESET
                        + IVORY + "  %-28s $%6.2f%n" + RESET,
                number, label, price
        );
    }

    private void printSuccess(String message) {

        System.out.println(SAGE + "  " + message + RESET);
    }

    private void printError(String message) {

        System.out.println(TERRACOTTA + "  " + message + RESET);
    }

}