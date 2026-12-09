package restaurant;

import java.util.Scanner;
import restaurant.console.CustomerConsole;
import restaurant.console.KitchenConsole;
import restaurant.kitchen.CommandInvoker;
import restaurant.kitchen.KitchenQueue;

/**
 * Entry point of the application. Creates the objects both consoles share and
 * shows the main menu, which leads to the customer or the kitchen console.
 */
public final class Main {
    private Main() {
    }

    /** Runs the main menu until the user selects Exit or input ends. */
    public static void main(String[] args) {
        System.out.println("Restaurant Ordering and Kitchen Management System");

        try (Scanner scanner = new Scanner(System.in)) {
            // One queue and one invoker are shared, so an order submitted by a
            // customer is immediately visible in the kitchen.
            KitchenQueue kitchenQueue = new KitchenQueue();
            CommandInvoker invoker = new CommandInvoker();
            CustomerConsole customerConsole = new CustomerConsole(scanner, kitchenQueue, invoker);
            // The same kitchen console is reused, so its active orders are kept
            // after returning to the main menu.
            KitchenConsole kitchenConsole = new KitchenConsole(scanner, kitchenQueue, invoker);

            while (true) {
                System.out.println("\n===== MAIN MENU =====");
                System.out.println("1. Customer");
                System.out.println("2. Kitchen");
                System.out.println("0. Exit");
                System.out.print("Enter your choice: ");

                if (!scanner.hasNextLine()) {
                    return;
                }

                switch (scanner.nextLine().trim()) {
                    case "1" -> customerConsole.run();
                    case "2" -> kitchenConsole.run();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            }
        }
    }
}
