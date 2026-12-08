package restaurant.menu;

import java.math.BigDecimal;

/** The sauces a customer can add. Prices are in Turkish lira. */
public enum SauceType {
    KETCHUP("Ketchup", new BigDecimal("10.00")),
    MAYONNAISE("Mayonnaise", new BigDecimal("10.00")),
    BBQ("BBQ Sauce", new BigDecimal("20.00")),
    GARLIC("Garlic Sauce", new BigDecimal("15.00"));

    private final String displayName;
    private final BigDecimal price;

    SauceType(String displayName, BigDecimal price) {
        this.displayName = displayName;
        this.price = price;
    }

    public String displayName() {
        return displayName;
    }

    public BigDecimal price() {
        return price;
    }
}
