package org.example.restaurant;

import org.example.product.*;

import java.util.ArrayList;

public class Menu {

    private ArrayList<MenuItem> products;

    public Menu() {
        this.products = new ArrayList<>();
        initializeMenu();
    }

    private void initializeMenu() {
        initializeGrillSets();
        initializeKitchenDishes();
        initializeSides();
        initializeDrinks();
    }

    // Creates each grill selection in all three portion sizes.
    private void initializeGrillSets() {

        addGrillSizes("Beef", 29.00, 49.00, 69.00);
        addGrillSizes("Pork", 23.00, 39.00, 55.00);
        addGrillSizes("Chicken", 21.00, 35.00, 49.00);
        addGrillSizes("Seafood", 29.00, 49.00, 69.00);
        addGrillSizes("Assorted", 32.00, 55.00, 75.00);
    }

    // Reuses the same setup for each grill selection.
    private void addGrillSizes(String type, double small,
                               double medium, double large) {

        products.add(new GrillSet(type + " Grill Set",
                small, "SO", type, "Table Grill"));

        products.add(new GrillSet(type + " Grill Set",
                medium, "JUNG", type, "Table Grill"));

        products.add(new GrillSet(type + " Grill Set",
                large, "DAE", type, "Table Grill"));
    }

    private void initializeKitchenDishes() {

        products.add(new KitchenDish(
                "Galbi-jjim", 28.00, "Traditional"));

        products.add(new KitchenDish(
                "ONGI Ramyun", 9.00, "Standard"));

        products.add(new KitchenDish(
                "Sundubu-jjigae", 14.00, "Standard"));

        products.add(new KitchenDish(
                "Beef & Radish Soup", 12.00, "Traditional"));

        products.add(new KitchenDish(
                "Yukgaejang", 15.00, "Traditional"));
    }

    private void initializeSides() {

        products.add(new Side("Steamed Rice", 2.00));
        products.add(new Side("Steamed Egg", 5.00));
        products.add(new Side("Japchae", 7.00));
        products.add(new Side("Grilled Rice Cakes", 4.00));
        products.add(new Side("Scallion Salad", 3.00));
        products.add(new Side("Lettuce Wrap Basket", 3.00));
    }

    private void initializeDrinks() {

        addDrinkSizes("Coca-Cola");
        addDrinkSizes("Diet Coke");
        addDrinkSizes("Sprite");
        addDrinkSizes("Lemonade");
        addDrinkSizes("Iced Tea");
        addDrinkSizes("Barley Tea");

        products.add(new Drink("Sikhye", 3.50, "Can", false));
        products.add(new Drink("Milkis", 3.00, "Can", false));
        products.add(new Drink("Korean Pear Juice",
                3.50, "Can", false));

        products.add(new Drink("Water", 0.00, "Glass", false));

        products.add(new Drink("Chamisul", 12.00, "Bottle", true));
        products.add(new Drink("Jinro", 12.00, "Bottle", true));

        products.add(new Drink("Cass", 6.00, "Bottle", true));
        products.add(new Drink("Terra", 6.00, "Bottle", true));
        products.add(new Drink("Hite", 6.00, "Bottle", true));

        products.add(new Drink("Makgeolli", 14.00, "Bottle", true));
        products.add(new Drink("Bokbunja", 18.00, "Bottle", true));
    }

    // Creates three sizes for fountain drinks and teas.
    private void addDrinkSizes(String name) {

        products.add(new Drink(name, 2.00, "Small", false));
        products.add(new Drink(name, 2.50, "Medium", false));
        products.add(new Drink(name, 3.00, "Large", false));
    }

    public ArrayList<MenuItem> getProducts() {
        return new ArrayList<>(products);
    }

    // Filters the catalog by product type for menu navigation.
    public ArrayList<MenuItem> getProductsByType(
            Class<? extends MenuItem> type) {

        ArrayList<MenuItem> results = new ArrayList<>();

        for (MenuItem product : products) {
            if (type.isInstance(product)) {
                results.add(product);
            }
        }

        return results;
    }

    // Creates an independent product so customization
    // does not change the original menu.
    public MenuItem createProduct(MenuItem product) {

        if (product instanceof GrillSet grillSet) {

            GrillSet copy = new GrillSet(
                    grillSet.getName(),
                    grillSet.getBasePrice(),
                    grillSet.getSize(),
                    grillSet.getBaseType(),
                    grillSet.getPreparation()
            );

            for (AddOn addOn : grillSet.getAddOns()) {
                copy.addSelection(new AddOn(
                        addOn.getName(),
                        addOn.getCategory(),
                        addOn.getBasePrice(),
                        addOn.isExtraPortion()
                ));
            }

            for (String sauce : grillSet.getSauces()) {
                copy.addSauce(sauce);
            }

            return copy;

        } else if (product instanceof KitchenDish dish) {

            KitchenDish copy = new KitchenDish(
                    dish.getName(),
                    dish.getBasePrice(),
                    dish.getPreparation()
            );

            for (AddOn addOn : dish.getAddOns()) {
                copy.addSelection(new AddOn(
                        addOn.getName(),
                        addOn.getCategory(),
                        addOn.getBasePrice(),
                        addOn.isExtraPortion()
                ));
            }

            return copy;

        } else if (product instanceof Drink drink) {

            return new Drink(
                    drink.getName(),
                    drink.getBasePrice(),
                    drink.getSize(),
                    drink.isAlcoholic()
            );

        } else if (product instanceof Side) {

            return new Side(
                    product.getName(),
                    product.getBasePrice()
            );
        }

        throw new IllegalArgumentException("Unknown product type.");
    }
}