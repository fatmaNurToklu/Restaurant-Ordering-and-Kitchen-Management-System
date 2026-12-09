package restaurant.console;

import restaurant.kitchen.*;
import restaurant.order.Order;
import restaurant.order.TransitionResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Kitchen side of the console. Starts the next order through
 * {@link StartNextOrderCommand} (Command) and lets staff mark active orders
 * ready and deliver them. Each order's state decides whether an action is
 * allowed (State).
 */
public class KitchenConsole {

    private final Scanner scanner;
    private final KitchenQueue kitchenQueue;
    private final CommandInvoker invoker;
    // Orders that have been started and not yet delivered.
    private final List<Order> activeOrders = new ArrayList<>();

    public KitchenConsole(Scanner scanner,
                          KitchenQueue kitchenQueue,
                          CommandInvoker invoker) {

        this.scanner = scanner;
        this.kitchenQueue = kitchenQueue;
        this.invoker = invoker;
    }

    /** Shows the kitchen menu until the user selects Back. Active orders are kept. */
    public void run() {
        while (true) {
            System.out.println("\n===== KITCHEN MENU =====");
            System.out.println("Waiting orders: " + kitchenQueue.size());

            System.out.println("1. Start next order");
            System.out.println("2. Mark order ready");
            System.out.println("3. Deliver order");
            System.out.println("4. Show active orders");
            System.out.println("0. Back");

            System.out.print("Enter your choice: ");

            if (!scanner.hasNextLine()) {
                return;
            }

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> startNextOrder();
                case "2" -> markReady();
                case "3" -> deliver();
                case "4" -> showActiveOrders();
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void startNextOrder() {
        CommandResult result = invoker.run(
            new StartNextOrderCommand(kitchenQueue)
        );

        switch (result.status()) {
            case SUCCESS -> {
                activeOrders.add(result.startedOrder().orElseThrow());
                System.out.println("Order is now Preparing.");
            }

            case EMPTY_QUEUE ->
                System.out.println("No waiting orders.");

            case INVALID_STATE ->
                System.out.println("Cannot start this order.");
        }
    }

    private void showActiveOrders() {
        if (activeOrders.isEmpty()) {
            System.out.println("No active orders.");
            return;
        }

        for (int i = 0; i < activeOrders.size(); i++) {
            Order order = activeOrders.get(i);

            System.out.println(
                (i + 1) + ". Order - " + order.getStatus()
            );

            order.getItems().forEach(item ->
                System.out.println("   " + item.getName())
            );
        }
    }

    /** Asks the user to pick an active order. Returns null if there is none or the input is invalid. */
    private Order selectOrder() {
        showActiveOrders();

        if (activeOrders.isEmpty()) {
            return null;
        }

        System.out.print("Select order number: ");

        if (!scanner.hasNextLine()) {
            return null;
        }

        try {
            int index = Integer.parseInt(scanner.nextLine().trim()) - 1;

            if (index >= 0 && index < activeOrders.size()) {
                return activeOrders.get(index);
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
            return null;
        }

        System.out.println("Invalid order selection.");
        return null;
    }

    private void markReady() {
        Order order = selectOrder();

        if (order == null) {
            return;
        }

        if (order.markReady() == TransitionResult.SUCCESS) {
            System.out.println("Order is now Ready.");
        } else {
            System.out.println("Invalid state transition.");
        }
    }

    private void deliver() {
        Order order = selectOrder();

        if (order == null) {
            return;
        }

        // A delivered order no longer needs kitchen actions.
        if (order.deliver() == TransitionResult.SUCCESS) {
            activeOrders.remove(order);
            System.out.println("Order Delivered.");
        } else {
            System.out.println("Cannot deliver this order.");
        }
    }
}
