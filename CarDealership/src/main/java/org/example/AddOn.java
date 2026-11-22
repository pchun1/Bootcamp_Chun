package org.example;

import java.math.BigDecimal;

public class AddOn {

    // Add-on information
    private String name;
    private BigDecimal price;

    // Constructor
    public AddOn(String name, BigDecimal price) {
        this.name = name;
        this.price = price;
    }

    // Getters
    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }
}