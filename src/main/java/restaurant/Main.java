package restaurant;

import java.util.Scanner;
import restaurant.console.CustomerConsole;
import restaurant.console.KitchenConsole;
import restaurant.kitchen.CommandInvoker;
import restaurant.kitchen.KitchenQueue;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("Restaurant Ordering and Kitchen Management System");

        try (Scanner scanner = new Scanner(System.in)) {
            KitchenQueue kitchenQueue = new KitchenQueue();
            CommandInvoker invoker = new CommandInvoker();
            CustomerConsole customerConsole = new CustomerConsole(scanner, kitchenQueue, invoker);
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
