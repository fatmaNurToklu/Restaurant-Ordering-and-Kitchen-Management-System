package restaurant.order;

final class PreparingState implements OrderState {
    @Override
    public OrderStatus status() {
        return OrderStatus.PREPARING;
    }

    @Override
    public TransitionResult markReady(Order order) {
        return order.transitionTo(new ReadyState());
    }
}
