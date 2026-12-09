package restaurant.order;

/** The order is ready. Only deliver() is allowed; it moves the order to Delivered. ConcreteState in the State pattern. */
final class ReadyState implements OrderState {
    @Override
    public OrderStatus status() {
        return OrderStatus.READY;
    }

    @Override
    public TransitionResult deliver(Order order) {
        return order.transitionTo(new DeliveredState());
    }
}
