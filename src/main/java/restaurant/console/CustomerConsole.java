package restaurant.console;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import restaurant.kitchen.CommandInvoker;
import restaurant.kitchen.CommandResult;
import restaurant.kitchen.CommandStatus;
import restaurant.kitchen.KitchenQueue;
import restaurant.kitchen.SubmitOrderCommand;
import restaurant.menu.CheeseDecorator;
import restaurant.menu.Menu;
import restaurant.menu.MenuItem;
import restaurant.menu.SauceDecorator;
import restaurant.menu.SauceType;
import restaurant.order.Order;
import restaurant.order.OrderBuilder;

/**
 * Customer side of the console. The customer picks base items, customizes
 * them with add-ons (Decorator), collects them into one order (Builder), and
 * submits the order to the kitchen through {@link SubmitOrderCommand} (Command).
 */
public class CustomerConsole {
    static final String EMPTY_ORDER_MESSAGE = "Add at least one item before submitting the order.";

    private final Scanner scanner;
    private final KitchenQueue kitchenQueue;
    private final CommandInvoker invoker;

    // One builder per order. The list only mirrors the builder's items for display.
    private OrderBuilder builder = new OrderBuilder();
    private final List<MenuItem> currentItems = new ArrayList<>();

    public CustomerConsole(Scanner scanner, KitchenQueue kitchenQueue, CommandInvoker invoker) {
        this.scanner = scanner;
        this.kitchenQueue = kitchenQueue;
        this.invoker = invoker;
    }

    /** Shows the customer menu until the user selects Back. An unsubmitted order is kept. */
    public void run() {
        while (true) {
            System.out.println("\n===== CUSTOMER MENU =====");
            printCurrentOrder();
            System.out.println("1. Add item");
            System.out.println("2. Submit order");
            System.out.println("0. Back");
            System.out.print("Enter your choice: ");

            String choice = readLine();
            if (choice == null) {
                return;
            }

            switch (choice) {
                case "1" -> {
                    if (!addItem()) {
                        return;
                    }
                }
                case "2" -> submitOrder();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    /** Returns false only when input has ended. */
    private boolean addItem() {
        List<MenuItem> baseItems = Menu.baseItems();
        System.out.println("\n----- MENU -----");
        for (int i = 0; i < baseItems.size(); i++) {
            MenuItem base = baseItems.get(i);
            System.out.println((i + 1) + ". " + base.getName() + " - " + formatPrice(base.getPrice()));
        }
        System.out.println("0. Cancel");
        System.out.print("Select an item: ");

        String input = readLine();
        if (input == null) {
            return false;
        }
        if (input.equals("0")) {
            return true;
        }
        int index = parseIndex(input, baseItems.size());
        if (index < 0) {
            System.out.println("Invalid item.");
            return true;
        }

        MenuItem item = chooseAddOns(baseItems.get(index));
        if (item == null) {
            return false;
        }

        builder.addItem(item);
        currentItems.add(item);
        System.out.println("Added: " + item.getName() + " - " + formatPrice(item.getPrice()));
        return true;
    }

    /** Wraps the item with each add-on the customer selects. Returns null when input has ended. */
    private MenuItem chooseAddOns(MenuItem item) {
        SauceType[] sauces = SauceType.values();
        while (true) {
            System.out.println("\nCurrent item: " + item.getName() + " - " + formatPrice(item.getPrice()));
            System.out.println("1. Cheese (+" + formatPrice(CheeseDecorator.PRICE) + ")");
            for (int i = 0; i < sauces.length; i++) {
                System.out.println((i + 2) + ". " + sauces[i].displayName() + " (+" + formatPrice(sauces[i].price()) + ")");
            }
            System.out.println("0. Done");
            System.out.print("Add an add-on: ");

            String input = readLine();
            if (input == null) {
                return null;
            }
            if (input.equals("0")) {
                return item;
            }

            int index = parseIndex(input, sauces.length + 1);
            if (index == 0) {
                item = new CheeseDecorator(item);
            } else if (index > 0) {
                item = new SauceDecorator(item, sauces[index - 1]);
            } else {
                System.out.println("Invalid add-on.");
            }
        }
    }

    private void submitOrder() {
        Order order;
        try {
            order = builder.build();
        } catch (IllegalStateException e) {
            System.out.println(EMPTY_ORDER_MESSAGE);
            return;
        }

        CommandResult result = invoker.run(new SubmitOrderCommand(kitchenQueue, order));
        if (result.status() == CommandStatus.SUCCESS) {
            System.out.println("Order submitted to the kitchen. Total: " + formatPrice(total(order.getItems())));
            builder = new OrderBuilder();
            currentItems.clear();
        } else {
            System.out.println("The order could not be submitted.");
        }
    }

    private void printCurrentOrder() {
        if (currentItems.isEmpty()) {
            System.out.println("Current order: empty");
            return;
        }
        System.out.println("Current order:");
        for (MenuItem item : currentItems) {
            System.out.println("   " + item.getName() + " - " + formatPrice(item.getPrice()));
        }
        System.out.println("   Total: " + formatPrice(total(currentItems)));
    }

    private String readLine() {
        return scanner.hasNextLine() ? scanner.nextLine().trim() : null;
    }

    /** Converts a 1-based menu number to a 0-based index, or returns -1 if it is invalid. */
    private static int parseIndex(String input, int size) {
        try {
            int index = Integer.parseInt(input) - 1;
            return index >= 0 && index < size ? index : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static BigDecimal total(List<MenuItem> items) {
        return items.stream().map(MenuItem::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static String formatPrice(BigDecimal price) {
        return price.toPlainString() + " TL";
    }
}
