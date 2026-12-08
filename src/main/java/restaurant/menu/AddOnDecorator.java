package restaurant.menu;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Base class for add-ons. Each decorator wraps another {@link MenuItem},
 * appends its own name, and adds its own price to the wrapped item's price.
 */
public abstract class AddOnDecorator implements MenuItem {
    private final MenuItem item;

    protected AddOnDecorator(MenuItem item) {
        this.item = Objects.requireNonNull(item, "item");
    }

    protected abstract String addOnName();

    protected abstract BigDecimal addOnPrice();

    @Override
    public final String getName() {
        return item.getName() + " + " + addOnName();
    }

    @Override
    public final BigDecimal getPrice() {
        return item.getPrice().add(addOnPrice());
    }
}
