package restaurant.menu;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Adds one sauce to a menu item. Wrap an item several times to add several
 * sauces, for example ketchup and mayonnaise.
 */
public final class SauceDecorator extends AddOnDecorator {
    private final SauceType sauce;

    public SauceDecorator(MenuItem item, SauceType sauce) {
        super(item);
        this.sauce = Objects.requireNonNull(sauce, "sauce");
    }

    @Override
    protected String addOnName() {
        return sauce.displayName();
    }

    @Override
    protected BigDecimal addOnPrice() {
        return sauce.price();
    }
}
