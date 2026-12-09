package restaurant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class MainTest {
    @Test
    void processesTwoOrdersInSubmissionOrderAcrossConsoleVisits() {
        // Submit a burger with cheese and ketchup, then a plain burger, then return to Main.
        String orders = "1\n1\n1\n1\n2\n0\n2\n1\n1\n0\n2\n0\n";
        // Start the first order, return to Main, and reopen the kitchen.
        String reopenKitchen = "2\n1\n0\n2\n";
        // Try early delivery, mark the first order ready, deliver it, and start the second.
        String prepareAndDeliver = "3\n1\n2\n1\n3\n1\n1\n4\n0\n0\n";

        String output = runMain(orders + reopenKitchen + prepareAndDeliver);
        assertEquals(2, output.lines().filter(line -> line.contains("Order submitted to the kitchen.")).count());
        assertTrue(output.contains("Waiting orders: 2"));

        List<String> events = output.lines()
                .filter(line -> line.contains("Order is now ") || line.contains("Cannot deliver this order.")
                        || line.contains("Order Delivered."))
                .map(line -> line.substring(line.lastIndexOf(": ") + 2))
                .toList();
        assertEquals(List.of("Order is now Preparing.", "Cannot deliver this order.",
                "Order is now Ready.", "Order Delivered.", "Order is now Preparing."), events);

        List<String> activeItems = Pattern.compile("1\\. Order - (\\w+)\\R   ([^\\r\\n]+)")
                .matcher(output).results()
                .map(entry -> entry.group(1) + " " + entry.group(2))
                .toList();
        assertEquals(List.of("PREPARING Burger + Cheese + Ketchup", "PREPARING Burger + Cheese + Ketchup",
                "READY Burger + Cheese + Ketchup", "PREPARING Burger"), activeItems);
    }

    private static String runMain(String input) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (PrintStream capturedOut = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(capturedOut);
            Main.main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        return output.toString(StandardCharsets.UTF_8);
    }
}
