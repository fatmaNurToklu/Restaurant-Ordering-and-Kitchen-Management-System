package restaurant.kitchen;

import restaurant.order.Order;
import java.util.Optional;

/**
 * The outcome of a command. Only a successful {@link StartNextOrderCommand}
 * carries the order it started.
 */
public class CommandResult {

    private final CommandStatus status;
    private final Order startedOrder;

    public CommandResult(CommandStatus status, Order startedOrder) {
        this.status = status;
        this.startedOrder = startedOrder;
    }

    public CommandStatus status() {
        return status;
    }

    /** Returns the started order, or an empty Optional when the result carries no order. */
    public Optional<Order> startedOrder() {
        return Optional.ofNullable(startedOrder);
    }
}
