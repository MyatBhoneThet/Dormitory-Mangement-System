package dormitorymanagement;

import java.util.Scanner;

public class AdminModule {
    private Scanner scanner;

    public AdminModule(Scanner scanner) {
        this.scanner = scanner;
    }

    public void start() {
        System.out.println("\n=== Admin Login ===");
        System.out.print("Username: ");
        String user = scanner.nextLine();
        System.out.print("Password: ");
        String pass = scanner.nextLine();

        if (DatabaseHelper.authenticateAdmin(user, pass)) {
            System.out.println("Login Successful!");
            showAdminMenu();
        } else {
            System.out.println("Invalid credentials.");
        }
    }

    private void showAdminMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== Admin Dashboard ===");
            System.out.println("1. View All Rooms");
            System.out.println("2. Add New Room");
            System.out.println("3. View All Rentals");
            System.out.println("4. Logout");
            System.out.print("Select: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    DatabaseHelper.getAllRooms();
                    break;
                case "2":
                    System.out.print("Enter Room ID: ");
                    String id = scanner.nextLine();
                    System.out.print("Enter Type: ");
                    String type = scanner.nextLine();
                    System.out.print("Enter Monthly Rate: ");
                    try {
                        double rate = Double.parseDouble(scanner.nextLine());
                        DatabaseHelper.addRoom(id, type, rate);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid number.");
                    }
                    break;
                case "3":
                    DatabaseHelper.getAllRentals();
                    break;
                case "4":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }
}