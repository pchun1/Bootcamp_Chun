package org.example.product;

public class Side extends MenuItem {

    public Side(String name, double basePrice) {
        super(name, basePrice);
    }

    @Override
    public double calculatePrice() {
        return getBasePrice();
    }

    @Override
    public String getDescription() {
        return getName();
    }
}