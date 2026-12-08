package restaurant.menu;

import java.math.BigDecimal;
import java.util.List;

/** The base items the customer console offers. Prices are in Turkish lira. */
public final class Menu {
    private static final List<MenuItem> BASE_ITEMS = List.of(
            new BaseMenuItem("Burger", new BigDecimal("125.00")),
            new BaseMenuItem("Pizza", new BigDecimal("180.00")),
            new BaseMenuItem("Pasta", new BigDecimal("150.00")));

    private Menu() {
    }

    public static List<MenuItem> baseItems() {
        return BASE_ITEMS;
    }
}
