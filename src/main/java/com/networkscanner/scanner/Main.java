
package com.networkscanner.scanner;

import java.util.Scanner;

public class Main {

    private static final Scanner input = new Scanner(System.in);

    public static void main(String[] args) {

        System.out.println("=================================================");
        System.out.println("       PARALLEL AND DISTRIBUTED NETWORK SCANNER");
        System.out.println("=================================================");
        System.out.println("Java Version: 21");
        System.out.println("Project Version: 1.0");
        System.out.println("=================================================");

        boolean running = true;

        while (running) {

            displayMenu();

            System.out.print("Enter your choice: ");
            String choice = input.nextLine().trim();

            switch (choice) {

                case "1":
                    System.out.println("Network Discovery will be implemented in the next phase.");
                    break;

                case "2":
                    System.out.println("Sequential Scanning will be implemented in a later phase.");
                    break;

                case "3":
                    System.out.println("Parallel Scanning will be implemented in a later phase.");
                    break;

                case "4":
                    System.out.println("Distributed Scanning will be implemented in a later phase.");
                    break;

                case "5":
                    System.out.println("Performance Comparison will be implemented in a later phase.");
                    break;

                case "6":
                    System.out.println("Scan Results will be displayed in a later phase.");
                    break;

                case "7":
                    System.out.println("Report Export will be implemented in a later phase.");
                    break;

                case "8":
                    System.out.println("Performance Graphs will be implemented in a later phase.");
                    break;

                case "9":
                    running = false;
                    System.out.println("Exiting Network Scanner. Goodbye!");
                    break;

                default:
                    System.out.println("Invalid choice. Please enter a number from 1 to 9.");
            }

            System.out.println();
        }

        input.close();
    }

    private static void displayMenu() {

        System.out.println();
        System.out.println("==================== MAIN MENU ==================");
        System.out.println("1. Network Discovery");
        System.out.println("2. Sequential Port Scanning");
        System.out.println("3. Parallel Port Scanning");
        System.out.println("4. Distributed Port Scanning");
        System.out.println("5. Compare Performance");
        System.out.println("6. View Scan Results");
        System.out.println("7. Export Scan Report");
        System.out.println("8. View Performance Graphs");
        System.out.println("9. Exit");
        System.out.println("=================================================");
    }
}
