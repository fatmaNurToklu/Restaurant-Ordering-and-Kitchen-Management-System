package restaurant.order;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import restaurant.menu.MenuItem;

/**
 * Collects the items of one order and creates the {@link Order}.
 * Use one builder per order.
 */
public final class OrderBuilder {
    private final List<MenuItem> items = new ArrayList<>();

    public OrderBuilder addItem(MenuItem item) {
        items.add(Objects.requireNonNull(item, "item"));
        return this;
    }

    public Order build() {
        if (items.isEmpty()) {
            throw new IllegalStateException("Add at least one item before submitting the order.");
        }
        return new Order(items);
    }
}
