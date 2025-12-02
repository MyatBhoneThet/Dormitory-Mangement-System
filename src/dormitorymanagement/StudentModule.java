package dormitorymanagement;

import java.util.Scanner;

public class StudentModule {
    private Scanner scanner;
    // Temporary storage for student info (not in DB yet)
    private int tempId;
    private String tempName;
    private String tempContact;

    public StudentModule(Scanner scanner) {
        this.scanner = scanner;
    }

    public void start() {
        System.out.println("\n=== Student Information Input ===");

        // Manual Entry of ID
        while (true) {
            System.out.print("Enter your Student ID (Numbers only): ");
            try {
                String input = scanner.nextLine();
                tempId = Integer.parseInt(input);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid ID. Please enter digits only.");
            }
        }

        System.out.print("Enter your Name: ");
        tempName = scanner.nextLine();

        System.out.print("Enter Contact Info: ");
        tempContact = scanner.nextLine();

        System.out.println("Hello, " + tempName + ". You can now browse rooms.");
        System.out.println("(Note: Your info will be saved only when you rent a room)");

        showStudentMenu();
    }

    private void showStudentMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== Student Menu (" + tempId + ") ===");
            System.out.println("1. Search & Rent a Room");
            System.out.println("2. View My Rented Rooms (If any)");
            System.out.println("3. Exit to Main Menu");
            System.out.print("Select: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    rentProcess();
                    break;
                case "2":
                    // Checks DB. If not saved yet, this returns nothing.
                    DatabaseHelper.viewStudentRentals(tempId);
                    break;
                case "3":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void rentProcess() {
        System.out.println("\n--- Available Rooms ---");
        DatabaseHelper.getAllRooms();

        System.out.print("\nEnter Room ID you want to rent (or 'cancel'): ");
        String roomId = scanner.nextLine();

        if (roomId.equalsIgnoreCase("cancel")) return;

        // Check status locally first to save a DB write attempt
        if (DatabaseHelper.isRoomOccupied(roomId)) {
            System.out.println("Room is occupied or unavailable.");
            return;
        }

        System.out.print("Confirm renting Room " + roomId + "? (yes/no): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("yes")) {
            // HERE is where we finally save the student and the rental
            boolean success = DatabaseHelper.rentRoom(tempId, tempName, tempContact, roomId);

            if (success) {
                System.out.println("SUCCESS: Room rented! Your details have been saved.");
            } else {
                System.out.println("FAILED: Could not rent room (It may have just been taken).");
            }
        } else {
            System.out.println("Cancelled. No data saved.");
        }
    }
}