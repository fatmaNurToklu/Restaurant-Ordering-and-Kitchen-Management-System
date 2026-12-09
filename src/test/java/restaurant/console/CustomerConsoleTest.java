package restaurant.console;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import restaurant.kitchen.CommandInvoker;
import restaurant.kitchen.KitchenQueue;
import restaurant.kitchen.StartNextOrderCommand;
import restaurant.menu.MenuItem;
import restaurant.order.Order;
import restaurant.order.OrderStatus;

/**
 * Menu numbers used in the inputs below:
 * items 1 Burger, 2 Pizza, 3 Pasta;
 * add-ons 1 Cheese, 2 Ketchup, 3 Mayonnaise, 4 BBQ Sauce, 5 Garlic Sauce, 0 Done.
 */
class CustomerConsoleTest {
    private final PrintStream originalOut = System.out;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    private KitchenQueue queue;
    private CommandInvoker invoker;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        queue = new KitchenQueue();
        invoker = new CommandInvoker();
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    private CustomerConsole console(String input) {
        return new CustomerConsole(new Scanner(input), queue, invoker);
    }

    private Order startNext() {
        return invoker.run(new StartNextOrderCommand(queue)).startedOrder().orElseThrow();
    }

    private static List<String> names(Order order) {
        return order.getItems().stream().map(MenuItem::getName).toList();
    }

    @Test
    void submitsAnOrderWithAddOnsAndSeveralItems() {
        // Burger + Cheese + BBQ, then plain Pizza, then submit, then Back.
        console("1\n1\n1\n4\n0\n1\n2\n0\n2\n0\n").run();

        assertEquals(1, queue.size());
        Order order = startNext();
        assertEquals(List.of("Burger + Cheese + BBQ Sauce", "Pizza"), names(order));
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Total: 355.00 TL"));
    }

    @Test
    void emptyOrderIsNotSubmitted() {
        console("2\n0\n").run();

        assertTrue(queue.isEmpty());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains(CustomerConsole.EMPTY_ORDER_MESSAGE));
    }

    @Test
    void eachSubmissionStartsANewOrder() {
        // Burger, submit; submitting again right away is rejected as empty.
        console("1\n1\n0\n2\n2\n0\n").run();

        assertEquals(1, queue.size());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains(CustomerConsole.EMPTY_ORDER_MESSAGE));
    }

    @Test
    void ordersAreQueuedInSubmissionOrder() {
        // Demo scenario: an order with cheese and sauce, followed by a plain order.
        console("1\n1\n1\n2\n0\n2\n1\n1\n0\n2\n0\n").run();

        assertEquals(2, queue.size());
        Order first = startNext();
        assertEquals(List.of("Burger + Cheese + Ketchup"), names(first));
        assertEquals(OrderStatus.PREPARING, first.getStatus());
        assertEquals(1, queue.size());
    }

    @Test
    void unsubmittedOrderIsKeptAfterGoingBack() {
        CustomerConsole console = console("1\n3\n0\n0\n2\n0\n");

        console.run();
        assertTrue(queue.isEmpty());

        console.run();
        assertEquals(List.of("Pasta"), names(startNext()));
    }

    @Test
    void invalidInputIsIgnored() {
        // Bad main choice, bad item number, cancel, bad add-on, then Pasta with Garlic Sauce.
        console("x\n1\n9\n1\n0\n1\n3\n7\nabc\n5\n0\n2\n0\n").run();

        assertEquals(List.of("Pasta + Garlic Sauce"), names(startNext()));
    }

    @Test
    void endOfInputReturnsWithoutError() {
        console("1\n1\n1").run();

        assertTrue(queue.isEmpty());
    }
}
