package org.example;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

public class DealershipFileManager {

    // Load dealership information and inventory from CSV
    public Dealership getDealership() {

        try (BufferedReader reader = new BufferedReader(
                new FileReader("src/main/resources/inventory.csv"))) {

            // Check saved contracts
            ContractDataManager contractManager = new ContractDataManager();
            List<Integer> contractedVins = contractManager.getContractedVins();

            String line = reader.readLine();

            if (line == null) {
                throw new IOException("Inventory file is empty.");
            }

            String[] dealershipData = line.split("\\|", -1);

            if (dealershipData.length != 3) {
                throw new IOException("Invalid dealership information.");
            }

            // Create dealership object
            Dealership dealership = new Dealership(dealershipData[0],
                    dealershipData[1], dealershipData[2]);

            // Read vehicle information
            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] data = line.split("\\|", -1);

                if (data.length != 8) {
                    throw new IOException("Invalid vehicle row.");
                }

                int vin = Integer.parseInt(data[0]);

                // Keep contracted vehicles out of inventory
                if (contractedVins.contains(vin)) {
                    continue;
                }

                int year = Integer.parseInt(data[1]);
                int odometer = Integer.parseInt(data[6]);
                BigDecimal price = new BigDecimal(data[7]);

                // Check vehicle information
                if (vin <= 0 || year <= 0 || odometer < 0 ||
                        price.compareTo(BigDecimal.ZERO) <= 0 ||
                        data[2].isBlank() || data[3].isBlank() ||
                        data[4].isBlank() || data[5].isBlank()) {
                    throw new IOException("Invalid vehicle information.");
                }

                // Check for duplicate VIN
                for (Vehicle vehicle : dealership.getAllVehicles()) {
                    if (vehicle.getVin() == vin) {
                        throw new IOException("Duplicate VIN in inventory.");
                    }
                }

                // Create vehicle object
                Vehicle vehicle = new Vehicle(vin, year, data[2], data[3],
                        data[4], data[5], odometer, price);

                dealership.addVehicle(vehicle);
            }

            return dealership;

        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading dealership: " + e.getMessage());
            return null;
        }
    }

    // Save dealership information and inventory to CSV
    public boolean saveDealership(Dealership dealership) {

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter("src/main/resources/inventory.csv"))) {

            // Save dealership information
            writer.write(dealership.getName() + "|" +
                    dealership.getAddress() + "|" +
                    dealership.getPhone());

            writer.newLine();

            // Save all vehicles
            for (Vehicle vehicle : dealership.getAllVehicles()) {

                writer.write(vehicle.getVin() + "|" +
                        vehicle.getYear() + "|" +
                        vehicle.getMake() + "|" +
                        vehicle.getModel() + "|" +
                        vehicle.getVehicleType() + "|" +
                        vehicle.getColor() + "|" +
                        vehicle.getOdometer() + "|" +
                        vehicle.getPrice());

                writer.newLine();
            }

        } catch (IOException e) {
            System.out.println("Error saving dealership file: " + e.getMessage());
            return false;
        }

        return true;
    }
}