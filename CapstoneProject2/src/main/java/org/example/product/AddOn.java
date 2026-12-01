package org.example.product;

public class AddOn {

    private String name;
    private String category;
    private double basePrice;
    private boolean extraPortion;

    public AddOn(String name, String category,
                 double basePrice, boolean extraPortion) {

        this.name = name;
        this.category = category;
        this.basePrice = basePrice;
        this.extraPortion = extraPortion;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public boolean isExtraPortion() {
        return extraPortion;
    }

    // Adjusts the additional selection price by portion size.
    public double calculatePrice(String size) {

        double multiplier = switch (size.toUpperCase()) {
            case "JUNG" -> 2.0;
            case "DAE" -> 3.0;
            default -> 1.0;
        };

        double price = basePrice * multiplier;

    // Applies an additional charge for extra portions.
        if (extraPortion) {
            price += price * 0.5;
        }

        return price;
    }
}