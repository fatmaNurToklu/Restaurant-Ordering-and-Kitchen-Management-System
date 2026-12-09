package restaurant.kitchen;

import restaurant.order.Order;
import java.util.Optional;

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

    public Optional<Order> startedOrder() {
        return Optional.ofNullable(startedOrder);
    }
}
