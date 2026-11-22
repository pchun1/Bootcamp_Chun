package org.example;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class SalesContract extends Contract {

    // Sales information
    private BigDecimal salesTaxAmount;
    private BigDecimal recordingFee;
    private BigDecimal processingFee;
    private boolean finance;

    // Selected add-ons
    private List<AddOn> addOns = new ArrayList<>();

    // Constructor
    public SalesContract(String date, String customerName,
                         String customerEmail, Vehicle vehicle,
                         boolean finance) {

        super(date, customerName, customerEmail, vehicle);

        this.finance = finance;

        // Calculate sales fees
        salesTaxAmount = vehicle.getPrice().multiply(
                new BigDecimal("0.05"));

        recordingFee = new BigDecimal("100.00");

        if (vehicle.getPrice().compareTo(
                new BigDecimal("10000")) < 0) {
            processingFee = new BigDecimal("295.00");
        } else {
            processingFee = new BigDecimal("495.00");
        }
    }

    // Getters and Setters
    public BigDecimal getSalesTaxAmount() {
        return salesTaxAmount;
    }

    public void setSalesTaxAmount(BigDecimal salesTaxAmount) {
        this.salesTaxAmount = salesTaxAmount;
    }

    public BigDecimal getRecordingFee() {
        return recordingFee;
    }

    public void setRecordingFee(BigDecimal recordingFee) {
        this.recordingFee = recordingFee;
    }

    public BigDecimal getProcessingFee() {
        return processingFee;
    }

    public void setProcessingFee(BigDecimal processingFee) {
        this.processingFee = processingFee;
    }

    public boolean isFinance() {
        return finance;
    }

    public void setFinance(boolean finance) {
        this.finance = finance;
    }

    // Update vehicle and sales fees
    @Override
    public void setVehicle(Vehicle vehicle) {

        super.setVehicle(vehicle);

        salesTaxAmount = vehicle.getPrice().multiply(
                new BigDecimal("0.05"));

        recordingFee = new BigDecimal("100.00");

        if (vehicle.getPrice().compareTo(
                new BigDecimal("10000")) < 0) {
            processingFee = new BigDecimal("295.00");
        } else {
            processingFee = new BigDecimal("495.00");
        }
    }

    // Get selected add-ons
    public List<AddOn> getAddOns() {
        return new ArrayList<>(addOns);
    }

    // Add an option to the sale
    public void addAddOn(AddOn addOn) {

        if (!addOns.contains(addOn)) {
            addOns.add(addOn);
        }
    }

    // Calculate add-on total
    public BigDecimal getAddOnTotal() {

        BigDecimal total = new BigDecimal("0.00");

        for (AddOn addOn : addOns) {
            total = total.add(addOn.getPrice());
        }

        return total.setScale(2, RoundingMode.HALF_UP);
    }

    // Calculate total sale price
    @Override
    public BigDecimal getTotalPrice() {

        return getVehicle().getPrice()
                .add(salesTaxAmount)
                .add(recordingFee)
                .add(processingFee)
                .add(getAddOnTotal())
                .setScale(2, RoundingMode.HALF_UP);
    }

    // Calculate monthly payment
    @Override
    public BigDecimal getMonthlyPayment() {

        if (!finance) {
            return new BigDecimal("0.00");
        }

        double principal = getTotalPrice().doubleValue();
        double annualRate;
        int months;

        if (getVehicle().getPrice().compareTo(
                new BigDecimal("10000")) >= 0) {
            annualRate = 0.0425;
            months = 48;
        } else {
            annualRate = 0.0525;
            months = 24;
        }

        // Calculate monthly loan payment
        double monthlyRate = annualRate / 12;

        double payment = principal * monthlyRate /
                (1 - Math.pow(1 + monthlyRate, -months));

        return BigDecimal.valueOf(payment)
                .setScale(2, RoundingMode.HALF_UP);
    }
}