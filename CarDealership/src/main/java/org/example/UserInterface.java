package org.example;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class UserInterface {

    // Dealership information
    private Dealership dealership;

    // Read user input
    private Scanner scanner = new Scanner(System.in);

    // Constructor
    public UserInterface() {

    }

    // Load dealership from CSV
    private void init() {

        DealershipFileManager fileManager = new DealershipFileManager();
        this.dealership = fileManager.getDealership();
    }

    // Display main menu
    public void display() {

        init();

        if (dealership == null) {
            System.out.println("Unable to load dealership.");
            return;
        }

        int choice = 0;

        while (choice != 99) {

            System.out.println("\n===== AUDI MOTORHAUS =====");
            System.out.println("1 - Find vehicles within a price range");
            System.out.println("2 - Find vehicles by make / model");
            System.out.println("3 - Find vehicles by year range");
            System.out.println("4 - Find vehicles by color");
            System.out.println("5 - Find vehicles by mileage range");
            System.out.println("6 - Find vehicles by type");
            System.out.println("7 - List all vehicles");
            System.out.println("8 - Add a vehicle");
            System.out.println("9 - Remove a vehicle");
            System.out.println("10 - Sell or lease a vehicle");
            System.out.println("99 - Quit");
            System.out.print("Enter your choice: ");

            // Read user input
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());

                // Process menu selection
                switch (choice) {

                    case 1:
                        processGetByPriceRequest();
                        break;

                    case 2:
                        processGetByMakeModelRequest();
                        break;

                    case 3:
                        processGetByYearRequest();
                        break;

                    case 4:
                        processGetByColorRequest();
                        break;

                    case 5:
                        processGetByMileageRequest();
                        break;

                    case 6:
                        processGetByVehicleTypeRequest();
                        break;

                    case 7:
                        processGetAllVehiclesRequest();
                        break;

                    case 8:
                        processAddVehicleRequest();
                        break;

                    case 9:
                        processRemoveVehicleRequest();
                        break;

                    case 10:
                        processSellLeaseRequest();
                        break;

                    case 99:
                        System.out.println("Exiting dealership application...");
                        break;

                    default:
                        System.out.println("Invalid selection. Please try again.");
                }

            } catch (NumberFormatException e) {
                System.out.println("Invalid number entered. Please try again.");
            }
        }
    }

    // Display list of vehicles
    private void displayVehicles(List<Vehicle> vehicles) {

        if (vehicles.isEmpty()) {
            System.out.println("No matching vehicles found.");
            return;
        }

        // Display column headers
        System.out.printf(
                "%-8s %-6s %-12s %-14s %-10s %-10s %10s %12s%n",
                "VIN", "YEAR", "MAKE", "MODEL", "TYPE", "COLOR",
                "MILEAGE", "PRICE"
        );

        System.out.println(
                "---------------------------------------------------------------------------------------------------"
        );

        // Display vehicle information
        for (Vehicle vehicle : vehicles) {

            System.out.printf(
                    "%-8d %-6d %-12s %-14s %-10s %-10s %10d %12s%n",
                    vehicle.getVin(),
                    vehicle.getYear(),
                    vehicle.getMake(),
                    vehicle.getModel(),
                    vehicle.getVehicleType(),
                    vehicle.getColor(),
                    vehicle.getOdometer(),
                    "$" + vehicle.getPrice()
                            .setScale(2, java.math.RoundingMode.HALF_UP)
                            .toPlainString()
            );
        }
    }

    // List all dealership vehicles
    private void processGetAllVehiclesRequest() {

        List<Vehicle> vehicles = dealership.getAllVehicles();
        displayVehicles(vehicles);
    }

    // Search vehicles by price
    private void processGetByPriceRequest() {

        System.out.print("Enter minimum price: ");
        BigDecimal min = new BigDecimal(scanner.nextLine().trim());

        System.out.print("Enter maximum price: ");
        BigDecimal max = new BigDecimal(scanner.nextLine().trim());

        List<Vehicle> vehicles = dealership.getVehiclesByPrice(min, max);
        displayVehicles(vehicles);
    }

    // Search vehicles by make and model
    private void processGetByMakeModelRequest() {

        System.out.print("Enter vehicle make: ");
        String make = scanner.nextLine().trim();

        System.out.print("Enter vehicle model: ");
        String model = scanner.nextLine().trim();

        List<Vehicle> vehicles = dealership.getVehiclesByMakeModel(make, model);
        displayVehicles(vehicles);
    }

    // Search vehicles by year
    private void processGetByYearRequest() {

        System.out.print("Enter minimum year: ");
        int min = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Enter maximum year: ");
        int max = Integer.parseInt(scanner.nextLine().trim());

        List<Vehicle> vehicles = dealership.getVehiclesByYear(min, max);
        displayVehicles(vehicles);
    }

    // Search vehicles by color
    private void processGetByColorRequest() {

        System.out.print("Enter vehicle color: ");
        String color = scanner.nextLine().trim();

        List<Vehicle> vehicles = dealership.getVehiclesByColor(color);
        displayVehicles(vehicles);
    }

    // Search vehicles by mileage
    private void processGetByMileageRequest() {

        System.out.print("Enter minimum mileage: ");
        int min = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Enter maximum mileage: ");
        int max = Integer.parseInt(scanner.nextLine().trim());

        List<Vehicle> vehicles = dealership.getVehiclesByMileage(min, max);
        displayVehicles(vehicles);
    }

    // Search vehicles by type
    private void processGetByVehicleTypeRequest() {

        System.out.print("Enter vehicle type (car/SUV): ");
        String vehicleType = scanner.nextLine().trim();

        List<Vehicle> vehicles = dealership.getVehiclesByType(vehicleType);
        displayVehicles(vehicles);
    }

    // Add vehicle
    private void processAddVehicleRequest() {

        System.out.println("\n===== ADD VEHICLE =====");

        try {
            System.out.print("Enter VIN: ");
            int vin = Integer.parseInt(scanner.nextLine().trim());

            // Check saved contracts
            ContractDataManager contractManager = new ContractDataManager();

            if (contractManager.getContractedVins().contains(vin)) {
                System.out.println("This VIN already has a saved contract.");
                return;
            }

            // Check for duplicate VIN
            for (Vehicle vehicle : dealership.getAllVehicles()) {
                if (vehicle.getVin() == vin) {
                    System.out.println("Vehicle with this VIN already exists.");
                    return;
                }
            }

            System.out.print("Enter year: ");
            int year = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Enter make: ");
            String make = scanner.nextLine().trim();

            System.out.print("Enter model: ");
            String model = scanner.nextLine().trim();

            System.out.print("Enter vehicle type: ");
            String vehicleType = scanner.nextLine().trim();

            System.out.print("Enter color: ");
            String color = scanner.nextLine().trim();

            System.out.print("Enter mileage: ");
            int odometer = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Enter price: ");
            BigDecimal price = new BigDecimal(scanner.nextLine().trim());

            // Check vehicle information
            if (vin <= 0 || year <= 0 || odometer < 0 ||
                    price.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println(
                        "VIN, year and price must be positive. Mileage cannot be negative.");
                return;
            }

            if (make.isEmpty() || model.isEmpty() ||
                    vehicleType.isEmpty() || color.isEmpty() ||
                    make.contains("|") || model.contains("|") ||
                    vehicleType.contains("|") || color.contains("|")) {
                System.out.println("Vehicle details are required and cannot contain |.");
                return;
            }

            // Create and add vehicle
            Vehicle vehicle = new Vehicle(vin, year, make, model,
                    vehicleType, color, odometer, price);

            dealership.addVehicle(vehicle);

            // Save updated inventory
            DealershipFileManager fileManager = new DealershipFileManager();

            if (!fileManager.saveDealership(dealership)) {
                dealership.removeVehicle(vehicle);
                System.out.println("Vehicle could not be saved.");
                return;
            }

            System.out.println("Vehicle added to inventory.");

        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered. Vehicle was not added.");
        } catch (IOException e) {
            System.out.println("Unable to check saved contracts: " + e.getMessage());
        }
    }

    // Remove vehicle
    private void processRemoveVehicleRequest() {

        System.out.println("\n===== REMOVE VEHICLE =====");

        try {
            System.out.print("Enter VIN to remove: ");
            int vin = Integer.parseInt(scanner.nextLine().trim());

            // Find vehicle by VIN
            Vehicle vehicleToRemove = null;

            for (Vehicle vehicle : dealership.getAllVehicles()) {
                if (vehicle.getVin() == vin) {
                    vehicleToRemove = vehicle;
                    break;
                }
            }

            if (vehicleToRemove != null) {

                // Remove vehicle from inventory
                dealership.removeVehicle(vehicleToRemove);

                // Save updated inventory
                DealershipFileManager fileManager = new DealershipFileManager();

                if (!fileManager.saveDealership(dealership)) {
                    dealership.addVehicle(vehicleToRemove);
                    System.out.println("Vehicle removal could not be saved.");
                    return;
                }

                System.out.println("Vehicle removed from inventory.");

            } else {
                System.out.println("Vehicle not found.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid VIN. Please enter a number.");
        }
    }

    // Sell or lease a vehicle
    private void processSellLeaseRequest() {

        System.out.println("\n===== SELL / LEASE VEHICLE =====");

        try {
            System.out.print("Enter VIN: ");
            int vin = Integer.parseInt(scanner.nextLine().trim());

            // Find vehicle by VIN
            Vehicle selectedVehicle = null;

            for (Vehicle vehicle : dealership.getAllVehicles()) {
                if (vehicle.getVin() == vin) {
                    selectedVehicle = vehicle;
                    break;
                }
            }

            if (selectedVehicle == null) {
                System.out.println("Vehicle not found.");
                return;
            }

            System.out.print("Enter sale or lease: ");
            String contractType = scanner.nextLine().trim();

            if (!contractType.equalsIgnoreCase("sale") &&
                    !contractType.equalsIgnoreCase("lease")) {
                System.out.println("Please enter sale or lease.");
                return;
            }

            // Get contract date
            LocalDate today = LocalDate.now();
            String date = today.format(DateTimeFormatter.BASIC_ISO_DATE);

            // Check lease eligibility
            if (contractType.equalsIgnoreCase("lease") &&
                    today.getYear() - selectedVehicle.getYear() > 3) {
                System.out.println("Vehicles over 3 years old cannot be leased.");
                return;
            }

            // Get customer information
            System.out.print("Enter customer name: ");
            String customerName = scanner.nextLine().trim();

            System.out.print("Enter customer email: ");
            String customerEmail = scanner.nextLine().trim();

            if (customerName.isEmpty() || customerEmail.isEmpty() ||
                    customerName.contains("|") || customerEmail.contains("|")) {
                System.out.println("Name and email are required and cannot contain |.");
                return;
            }

            Contract contract;

            // Create sales contract
            if (contractType.equalsIgnoreCase("sale")) {

                System.out.print("Would you like to finance? (yes/no): ");
                String financeChoice = scanner.nextLine().trim();

                if (!financeChoice.equalsIgnoreCase("yes") &&
                        !financeChoice.equalsIgnoreCase("no")) {
                    System.out.println("Please enter yes or no.");
                    return;
                }

                boolean finance = financeChoice.equalsIgnoreCase("yes");

                SalesContract sale = new SalesContract(date, customerName,
                        customerEmail, selectedVehicle, finance);

                processAddOnsRequest(sale);
                contract = sale;

            } else {
                // Create lease contract
                contract = new LeaseContract(date, customerName,
                        customerEmail, selectedVehicle);
            }

            // Display selected add-ons
            if (contract instanceof SalesContract) {

                SalesContract sale = (SalesContract) contract;

                for (AddOn addOn : sale.getAddOns()) {
                    System.out.println(addOn.getName() + ": $" + addOn.getPrice());
                }

                System.out.println("Add-on total: $" + sale.getAddOnTotal());
            }

            // Display contract pricing
            System.out.println("Total price: $" + contract.getTotalPrice());
            System.out.println("Monthly payment: $" + contract.getMonthlyPayment());

            // Save contract first
            ContractDataManager contractManager = new ContractDataManager();

            if (!contractManager.saveContract(contract)) {
                System.out.println("Transaction stopped. Vehicle remains in inventory.");
                return;
            }

            // Remove vehicle from inventory
            dealership.removeVehicle(selectedVehicle);

            // Save updated inventory
            DealershipFileManager fileManager = new DealershipFileManager();

            if (!fileManager.saveDealership(dealership)) {
                System.out.println("Contract saved, but inventory could not be saved.");
                System.out.println("Do not record this contract again.");
                return;
            }

            System.out.println("Contract saved and vehicle removed from inventory.");

        } catch (NumberFormatException e) {
            System.out.println("Invalid VIN. Please enter a number.");
        }
    }

    // Select vehicle add-ons
    private void processAddOnsRequest(SalesContract sale) {

        List<AddOn> options = new ArrayList<>();

        options.add(new AddOn("Nitrogen tires", new BigDecimal("49.00")));
        options.add(new AddOn("Window tinting", new BigDecimal("199.00")));
        options.add(new AddOn("All-season floor mats", new BigDecimal("99.00")));
        options.add(new AddOn("Splash guards", new BigDecimal("79.00")));
        options.add(new AddOn("Cargo tray", new BigDecimal("89.00")));
        options.add(new AddOn("Wheel locks", new BigDecimal("59.00")));

        while (true) {

            System.out.println("\n===== VEHICLE ADD-ONS =====");

            // Display available options
            for (int i = 0; i < options.size(); i++) {

                AddOn addOn = options.get(i);

                System.out.println((i + 1) + " - " +
                        addOn.getName() + " - $" + addOn.getPrice());
            }

            System.out.println("0 - Done / No more add-ons");
            System.out.print("Enter your choice: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());

                if (choice == 0) {
                    return;
                }

                if (choice < 1 || choice > options.size()) {
                    System.out.println("Invalid selection. Please try again.");
                    continue;
                }

                // Get selected option
                AddOn selected = options.get(choice - 1);

                if (sale.getAddOns().contains(selected)) {
                    System.out.println("This add-on is already selected.");
                    continue;
                }

                sale.addAddOn(selected);

                System.out.println("Added: " + selected.getName());
                System.out.println("Add-on total: $" + sale.getAddOnTotal());

            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}