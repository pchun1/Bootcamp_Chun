package org.example.restaurant;

import org.example.product.*;

import java.util.ArrayList;

public class Menu {

    private ArrayList<MenuItem> products;
    private ArrayList<AddOn> meats;
    private ArrayList<AddOn> vegetables;
    private ArrayList<AddOn> toppings;
    private ArrayList<String> sauces;

    public Menu() {
        this.products = new ArrayList<>();
        this.meats = new ArrayList<>();
        this.vegetables = new ArrayList<>();
        this.toppings = new ArrayList<>();
        this.sauces = new ArrayList<>();

        initializeMenu();
        initializeCustomizations();
        initializeSignatureGrillSets();
    }

    private void initializeMenu() {
        initializeGrillSets();
        initializeKitchenDishes();
        initializeSides();
        initializeDrinks();
    }

    private void initializeGrillSets() {

        addGrillSizes("Beef", 29.00, 49.00, 69.00);
        addGrillSizes("Pork", 23.00, 39.00, 55.00);
        addGrillSizes("Chicken", 21.00, 35.00, 49.00);
        addGrillSizes("Seafood", 29.00, 49.00, 69.00);
        addGrillSizes("Assorted", 32.00, 55.00, 75.00);
    }

    // Creates each grill selection in all three portion sizes.
    private void addGrillSizes(String type, double small,
                               double medium, double large) {

        products.add(new GrillSet(type + " Grill Set",
                small, "SO", type, "Table Grill"));

        products.add(new GrillSet(type + " Grill Set",
                medium, "JUNG", type, "Table Grill"));

        products.add(new GrillSet(type + " Grill Set",
                large, "DAE", type, "Table Grill"));
    }

    // Signature sets reuse existing ingredients and pricing rules.
    private void initializeSignatureGrillSets() {

        addSignatureSizes(
                "ONGI House Signature",
                "Assorted",
                32.00, 55.00, 75.00,
                "Ssamjang",
                "Beef Brisket",
                "Pork Belly",
                "Assorted Vegetables"
        );

        addSignatureSizes(
                "Seoul Signature",
                "Beef",
                29.00, 49.00, 69.00,
                "House Soy Sauce",
                "Bulgogi",
                "Onions",
                "Garlic"
        );

        addSignatureSizes(
                "Land & Sea Signature",
                "Beef",
                29.00, 49.00, 69.00,
                "Sesame Oil & Salt",
                "Beef Brisket",
                "Shrimp",
                "King Oyster Mushrooms"
        );
    }

    private void addSignatureSizes(
            String name, String type,
            double small, double medium, double large,
            String sauce, String... additions) {

        addSignatureSet(name, type, small,
                "SO", sauce, additions);

        addSignatureSet(name, type, medium,
                "JUNG", sauce, additions);

        addSignatureSet(name, type, large,
                "DAE", sauce, additions);
    }

    // Creates an independent preset for each portion size.
    private void addSignatureSet(
            String name, String type, double basePrice,
            String size, String sauce, String... additions) {

        GrillSet grillSet = new GrillSet(
                name,
                basePrice,
                size,
                type,
                "Table Grill"
        );

        for (String additionName : additions) {

            AddOn original = findGrillAddOn(additionName);

            grillSet.addSelection(
                    createAddOn(original, false)
            );
        }

        grillSet.addSauce(sauce);

        products.add(grillSet);
    }

    // Looks up existing ingredients instead of duplicating prices.
    private AddOn findGrillAddOn(String name) {

        for (AddOn meat : meats) {

            if (meat.getName().equalsIgnoreCase(name)) {
                return meat;
            }
        }

        for (AddOn vegetable : vegetables) {

            if (vegetable.getName().equalsIgnoreCase(name)) {
                return vegetable;
            }
        }

        throw new IllegalArgumentException(
                "Unknown grill addition: " + name);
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

        products.add(new Drink(
                "Sikhye", 3.50, "Can", false));

        products.add(new Drink(
                "Milkis", 3.00, "Can", false));

        products.add(new Drink(
                "Korean Pear Juice", 3.50, "Can", false));

        products.add(new Drink(
                "Water", 0.00, "Glass", false));

        products.add(new Drink(
                "Chamisul", 12.00, "Bottle", true));

        products.add(new Drink(
                "Jinro", 12.00, "Bottle", true));

        products.add(new Drink(
                "Cass", 6.00, "Bottle", true));

        products.add(new Drink(
                "Terra", 6.00, "Bottle", true));

        products.add(new Drink(
                "Hite", 6.00, "Bottle", true));

        products.add(new Drink(
                "Makgeolli", 14.00, "Bottle", true));

        products.add(new Drink(
                "Bokbunja", 18.00, "Bottle", true));
    }

    private void addDrinkSizes(String name) {

        products.add(new Drink(
                name, 2.00, "Small", false));

        products.add(new Drink(
                name, 2.50, "Medium", false));

        products.add(new Drink(
                name, 3.00, "Large", false));
    }

    private void initializeCustomizations() {
        initializeMeats();
        initializeVegetables();
        initializeToppings();
        initializeSauces();
    }

    private void initializeMeats() {

        meats.add(new AddOn(
                "Beef Brisket", "Meat", 6.00, false));

        meats.add(new AddOn(
                "Bulgogi", "Meat", 7.00, false));

        meats.add(new AddOn(
                "Pork Belly", "Meat", 5.00, false));

        meats.add(new AddOn(
                "Marinated Chicken", "Meat", 4.00, false));

        meats.add(new AddOn(
                "Shrimp", "Meat", 6.00, false));
    }

    private void initializeVegetables() {

        vegetables.add(new AddOn(
                "King Oyster Mushrooms",
                "Vegetable", 3.00, false));

        vegetables.add(new AddOn(
                "Onions", "Vegetable", 1.50, false));

        vegetables.add(new AddOn(
                "Garlic", "Vegetable", 1.50, false));

        vegetables.add(new AddOn(
                "Assorted Vegetables",
                "Vegetable", 4.00, false));
    }

    private void initializeToppings() {

        toppings.add(new AddOn(
                "Egg", "Topping", 1.50, false));

        toppings.add(new AddOn(
                "Tofu", "Topping", 2.00, false));

        toppings.add(new AddOn(
                "Mushrooms", "Topping", 2.00, false));

        toppings.add(new AddOn(
                "Beef", "Topping", 4.00, false));
    }

    private void initializeSauces() {

        sauces.add("Ssamjang");
        sauces.add("Sesame Oil & Salt");
        sauces.add("Gochujang");
        sauces.add("House Soy Sauce");
    }

    public ArrayList<MenuItem> getProducts() {
        return new ArrayList<>(products);
    }

    public ArrayList<AddOn> getMeats() {
        return new ArrayList<>(meats);
    }

    public ArrayList<AddOn> getVegetables() {
        return new ArrayList<>(vegetables);
    }

    public ArrayList<AddOn> getToppings() {
        return new ArrayList<>(toppings);
    }

    public ArrayList<String> getSauces() {
        return new ArrayList<>(sauces);
    }

    // Filters the catalog by product type.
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

    // Creates an independent addition with the selected portion.
    public AddOn createAddOn(AddOn original, boolean extraPortion) {

        return new AddOn(
                original.getName(),
                original.getCategory(),
                original.getBasePrice(),
                extraPortion
        );
    }

    // Copies products to prevent customization of the original menu.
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

                copy.addSelection(
                        createAddOn(addOn, addOn.isExtraPortion())
                );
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

                copy.addSelection(
                        createAddOn(addOn, addOn.isExtraPortion())
                );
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