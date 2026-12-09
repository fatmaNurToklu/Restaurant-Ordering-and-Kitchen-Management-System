package restaurant.kitchen;

import restaurant.order.Order;
import restaurant.order.TransitionResult;
import java.util.Queue;
import java.util.ArrayDeque;

/**
 * Orders waiting in the kitchen, in first-in, first-out (FIFO) order.
 * Receiver in the Command pattern: both commands delegate their work here.
 */
public class KitchenQueue {

    private final Queue<Order> orders = new ArrayDeque<>();

    /** Adds an order to the end of the queue. */
    public CommandResult submitOrder(Order order) {
        orders.offer(order);
        return new CommandResult(CommandStatus.SUCCESS, null);
    }

    /**
     * Starts preparing the first order. The order is removed from the queue only
     * if it accepts the transition; otherwise it stays at the front.
     */
    public CommandResult startNextOrder() {
        // Look at the first order without removing it yet.
        Order order = orders.peek();

        if (order == null) {
            return new CommandResult(CommandStatus.EMPTY_QUEUE, null);
        }

        // The order's current state decides whether it can start (State pattern).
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
