package org.example.product;

import java.util.ArrayList;

public class KitchenDish extends MenuItem {

    private String preparation;
    private ArrayList<AddOn> addOns;

    public KitchenDish(String name, double basePrice,
                       String preparation) {

        super(name, basePrice);

        this.preparation = preparation;
        this.addOns = new ArrayList<>();
    }

    public String getPreparation() {
        return preparation;
    }

    public ArrayList<AddOn> getAddOns() {
        return new ArrayList<>(addOns);
    }

    public void addSelection(AddOn addOn) {
        addOns.add(addOn);
    }

    public void removeSelection(int index) {
        addOns.remove(index);
    }

    // Adds customization costs to the dish's base price.
    @Override
    public double calculatePrice() {

        double total = getBasePrice();

        for (AddOn addOn : addOns) {
            total += addOn.calculatePrice("SO");
        }

        return total;
    }

    @Override
    public String getDescription() {

        StringBuilder description = new StringBuilder();

        description.append(getName());
        description.append("\n  Preparation: ").append(preparation);

        for (AddOn addOn : addOns) {

            description.append("\n  + ").append(addOn.getName());

            if (addOn.isExtraPortion()) {
                description.append(" (Extra)");
            }
        }

        return description.toString();
    }
}