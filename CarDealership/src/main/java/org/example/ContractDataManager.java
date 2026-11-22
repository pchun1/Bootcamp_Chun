package org.example;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class ContractDataManager {

    // Save a sale or lease
    public boolean saveContract(Contract contract) {

        if (!(contract instanceof SalesContract) &&
                !(contract instanceof LeaseContract)) {
            System.out.println("Invalid contract type.");
            return false;
        }

        Vehicle vehicle = contract.getVehicle();

        // Get customer and vehicle information
        String contractData = contract.getDate() + "|" +
                contract.getCustomerName() + "|" +
                contract.getCustomerEmail() + "|" +
                vehicle.getVin() + "|" +
                vehicle.getYear() + "|" +
                vehicle.getMake() + "|" +
                vehicle.getModel() + "|" +
                vehicle.getVehicleType() + "|" +
                vehicle.getColor() + "|" +
                vehicle.getOdometer() + "|" +
                formatMoney(vehicle.getPrice());

        // Add sales information
        if (contract instanceof SalesContract) {

            SalesContract sale = (SalesContract) contract;

            // Get selected add-ons
            String addOnData = "";

            for (AddOn addOn : sale.getAddOns()) {

                if (!addOnData.isEmpty()) {
                    addOnData += ";";
                }

                addOnData += addOn.getName() + ":" +
                        formatMoney(addOn.getPrice());
            }

            if (addOnData.isEmpty()) {
                addOnData = "NONE";
            }

            contractData = "SALE|" + contractData + "|" +
                    formatMoney(sale.getSalesTaxAmount()) + "|" +
                    formatMoney(sale.getRecordingFee()) + "|" +
                    formatMoney(sale.getProcessingFee()) + "|" +
                    formatMoney(sale.getTotalPrice()) + "|" +
                    (sale.isFinance() ? "YES" : "NO") + "|" +
                    formatMoney(sale.getMonthlyPayment()) + "|" +
                    addOnData;

        } else {
            // Add lease information
            LeaseContract lease = (LeaseContract) contract;

            contractData = "LEASE|" + contractData + "|" +
                    formatMoney(lease.getExpectedEndingValue()) + "|" +
                    formatMoney(lease.getLeaseFee()) + "|" +
                    formatMoney(lease.getTotalPrice()) + "|" +
                    formatMoney(lease.getMonthlyPayment());
        }

        // Append contract to CSV
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter("src/main/resources/contracts.csv", true))) {

            writer.write(contractData);
            writer.newLine();

        } catch (IOException e) {
            System.out.println("Error saving contract file: " + e.getMessage());
            return false;
        }

        return true;
    }

    // Format money with two decimals
    private String formatMoney(BigDecimal amount) {

        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    // Read VINs from saved contracts
    public List<Integer> getContractedVins() throws IOException {

        List<Integer> vins = new ArrayList<>();
        File file = new File("src/main/resources/contracts.csv");

        if (!file.exists()) {
            return vins;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] data = line.split("\\|", -1);

                if (!(data[0].equals("SALE") &&
                        (data.length == 18 || data.length == 19)) &&
                        !(data[0].equals("LEASE") && data.length == 16)) {
                    throw new IOException("Invalid contract row.");
                }

                vins.add(Integer.parseInt(data[4]));
            }

        } catch (NumberFormatException e) {
            throw new IOException("Invalid VIN in contracts file.", e);
        }

        return vins;
    }
}