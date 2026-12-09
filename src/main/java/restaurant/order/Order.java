package restaurant.order;

import java.util.List;
import restaurant.menu.MenuItem;

/**
 * A customer's order. Context in the State pattern: each lifecycle action is
 * delegated to the current state object, which decides whether it is allowed.
 * Product in the Builder pattern: created by {@link OrderBuilder}.
 */
public final class Order {
    private final List<MenuItem> items;
    private OrderState state;

    /**
     * Creates an order in the Placed state. Stores an unmodifiable copy of the
     * items, so later changes to the given list do not affect the order.
     *
     * @throws IllegalArgumentException if the list is empty
     */
    public Order(List<MenuItem> items) {
        this.items = List.copyOf(items);
        if (this.items.isEmpty()) {
            throw new IllegalArgumentException("An order must contain at least one item.");
        }
        state = new PlacedState();
    }

    public List<MenuItem> getItems() {
        return items;
    }

    public OrderStatus getStatus() {
        return state.status();
    }

    /** Placed → Preparing. Returns INVALID_STATE in any other state. */
    public TransitionResult startPreparing() {
        return state.startPreparing(this);
    }

    /** Preparing → Ready. Returns INVALID_STATE in any other state. */
    public TransitionResult markReady() {
        return state.markReady(this);
    }

    /** Ready → Delivered. Returns INVALID_STATE in any other state. */
    public TransitionResult deliver() {
        return state.deliver(this);
    }

    // Package-private: only state objects can change the order's state.
    TransitionResult transitionTo(OrderState nextState) {
        state = nextState;
        return TransitionResult.SUCCESS;
    }
}
