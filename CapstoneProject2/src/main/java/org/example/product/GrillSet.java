package org.example.product;

import java.util.ArrayList;

public class GrillSet extends MenuItem {

    private String size;
    private String baseType;
    private String preparation;
    private ArrayList<AddOn> addOns;
    private ArrayList<String> sauces;

    public GrillSet(String name, double basePrice, String size,
                    String baseType, String preparation) {

        super(name, basePrice);

        this.size = size;
        this.baseType = baseType;
        this.preparation = preparation;
        this.addOns = new ArrayList<>();
        this.sauces = new ArrayList<>();
    }

    public String getSize() {
        return size;
    }

    public String getBaseType() {
        return baseType;
    }

    public String getPreparation() {
        return preparation;
    }

    public ArrayList<AddOn> getAddOns() {
        return addOns;
    }

    public ArrayList<String> getSauces() {
        return sauces;
    }

    public void addSelection(AddOn addOn) {
        addOns.add(addOn);
    }

    public void removeSelection(int index) {
        addOns.remove(index);
    }

    public void addSauce(String sauce) {
        sauces.add(sauce);
    }

    // Calculates the set price with all selected additions.
    @Override
    public double calculatePrice() {

        double total = getBasePrice();

        for (AddOn addOn : addOns) {
            total += addOn.calculatePrice(size);
        }

        return total;
    }

    // Builds an itemized description for the order summary and receipt.
    @Override
    public String getDescription() {

        StringBuilder description = new StringBuilder();

        description.append(size).append(" - ").append(getName());
        description.append("\n  Grill selection: ").append(baseType);
        description.append("\n  Preparation: ").append(preparation);

        for (AddOn addOn : addOns) {
            description.append("\n  + ").append(addOn.getName());

            if (addOn.isExtraPortion()) {
                description.append(" (Extra)");
            }
        }

        if (!sauces.isEmpty()) {
            description.append("\n  Sauces: ");
            description.append(String.join(", ", sauces));
        }

        description.append("\n  House banchan included");

        return description.toString();
    }
}