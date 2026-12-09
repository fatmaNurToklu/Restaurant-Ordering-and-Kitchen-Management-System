package restaurant.kitchen;

import restaurant.order.Order;

public class SubmitOrderCommand implements Command {

    private final KitchenQueue kitchenQueue;
    private final Order order;

    public SubmitOrderCommand(KitchenQueue kitchenQueue, Order order) {
        this.kitchenQueue = kitchenQueue;
        this.order = order;
    }

    @Override
    public CommandResult execute() {
        return kitchenQueue.submitOrder(order);
    }
}
