package restaurant.menu;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * A plain menu item without add-ons. This is the concrete component that
 * decorators wrap.
 */
public final class BaseMenuItem implements MenuItem {
    private final String name;
    private final BigDecimal price;

    public BaseMenuItem(String name, BigDecimal price) {
        this.name = Objects.requireNonNull(name, "name");
        this.price = Objects.requireNonNull(price, "price");
        if (name.isBlank()) {
            throw new IllegalArgumentException("A menu item must have a name.");
        }
        if (price.signum() < 0) {
            throw new IllegalArgumentException("A menu item price cannot be negative.");
        }
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public BigDecimal getPrice() {
        return price;
    }
}
