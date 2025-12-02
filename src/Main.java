import dormitorymanagement.AdminModule;
import dormitorymanagement.StudentModule;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean appRunning = true;

        System.out.println("******************************************");
        System.out.println("*      DORMITORY MANAGEMENT SYSTEM       *");
        System.out.println("******************************************");

        while (appRunning) {
            System.out.println("\n=== Main Menu ===");
            System.out.println("Are you a Student or an Admin?");
            System.out.println("1. Student");
            System.out.println("2. Admin");
            System.out.println("3. Exit System");
            System.out.print("Select Option (1-3): ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    new StudentModule(scanner).start();
                    break;
                case "2":
                    new AdminModule(scanner).start();
                    break;
                case "3":
                    System.out.println("Exiting system. Goodbye!");
                    appRunning = false;
                    break;
                default:
                    System.out.println("Invalid selection. Please try again.");
            }
        }
        scanner.close();
    }
}