package restaurant.kitchen;

import restaurant.order.Order;
import restaurant.order.TransitionResult;
import java.util.Queue;
import java.util.ArrayDeque;

public class KitchenQueue {

    private final Queue<Order> orders = new ArrayDeque<>();

    public CommandResult submitOrder(Order order) {
        orders.offer(order);
        return new CommandResult(CommandStatus.SUCCESS, null);
    }

    public CommandResult startNextOrder() {
        Order order = orders.peek();

        if (order == null) {
            return new CommandResult(CommandStatus.EMPTY_QUEUE, null);
        }

        TransitionResult result = order.startPreparing();

        if (result == TransitionResult.SUCCESS) {
            orders.poll();
            return new CommandResult(CommandStatus.SUCCESS, order);
        }

        return new CommandResult(CommandStatus.INVALID_STATE, null);
    }

    public int size() {
        return orders.size();
    }

    public boolean isEmpty() {
        return orders.isEmpty();
    }
}
