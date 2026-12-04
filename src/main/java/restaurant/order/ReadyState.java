package restaurant.order;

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
