package restaurant.menu;

import java.math.BigDecimal;

/**
 * An item that can be ordered. Component in the Decorator pattern: plain items
 * and items with add-ons are used the same way.
 */
public interface MenuItem {
    /** Returns the display name, including any add-ons. */
    String getName();

    /** Returns the price in Turkish lira, including any add-ons. */
    BigDecimal getPrice();
}
