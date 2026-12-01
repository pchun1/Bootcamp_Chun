package org.example.product;

public class Drink extends MenuItem {

    private String size;
    private boolean alcoholic;

    public Drink(String name, double basePrice,
                 String size, boolean alcoholic) {

        super(name, basePrice);

        this.size = size;
        this.alcoholic = alcoholic;
    }

    public String getSize() {
        return size;
    }

    public boolean isAlcoholic() {
        return alcoholic;
    }

    @Override
    public double calculatePrice() {
        return getBasePrice();
    }

    @Override
    public String getDescription() {
        return getName() + " (" + size + ")";
    }
}