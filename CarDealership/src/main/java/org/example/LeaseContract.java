package org.example;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class LeaseContract extends Contract {

    // Lease information
    private BigDecimal expectedEndingValue;
    private BigDecimal leaseFee;

    // Constructor
    public LeaseContract(String date, String customerName,
                         String customerEmail, Vehicle vehicle) {

        super(date, customerName, customerEmail, vehicle);

        // Calculate lease values
        expectedEndingValue = vehicle.getPrice().multiply(
                new BigDecimal("0.50"));

        leaseFee = vehicle.getPrice().multiply(
                new BigDecimal("0.07"));
    }

    // Getters and Setters
    public BigDecimal getExpectedEndingValue() {
        return expectedEndingValue;
    }

    public void setExpectedEndingValue(BigDecimal expectedEndingValue) {
        this.expectedEndingValue = expectedEndingValue;
    }

    public BigDecimal getLeaseFee() {
        return leaseFee;
    }

    public void setLeaseFee(BigDecimal leaseFee) {
        this.leaseFee = leaseFee;
    }

    // Update vehicle and lease values
    @Override
    public void setVehicle(Vehicle vehicle) {

        super.setVehicle(vehicle);

        expectedEndingValue = vehicle.getPrice().multiply(
                new BigDecimal("0.50"));

        leaseFee = vehicle.getPrice().multiply(
                new BigDecimal("0.07"));
    }

    // Calculate total lease price
    @Override
    public BigDecimal getTotalPrice() {

        return expectedEndingValue.add(leaseFee)
                .setScale(2, RoundingMode.HALF_UP);
    }

    // Calculate monthly lease payment
    @Override
    public BigDecimal getMonthlyPayment() {

        double principal = getTotalPrice().doubleValue();
        double monthlyRate = 0.04 / 12;
        int months = 36;

        // Calculate monthly payment
        double payment = principal * monthlyRate /
                (1 - Math.pow(1 + monthlyRate, -months));

        return BigDecimal.valueOf(payment)
                .setScale(2, RoundingMode.HALF_UP);
    }
}