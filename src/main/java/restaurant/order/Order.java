package restaurant.order;

import java.util.List;
import restaurant.menu.MenuItem;

public final class Order {
    private final List<MenuItem> items;
    private OrderState state;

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

    public TransitionResult startPreparing() {
        return state.startPreparing(this);
    }

    public TransitionResult markReady() {
        return state.markReady(this);
    }

    public TransitionResult deliver() {
        return state.deliver(this);
    }

    TransitionResult transitionTo(OrderState nextState) {
        state = nextState;
        return TransitionResult.SUCCESS;
    }
}
