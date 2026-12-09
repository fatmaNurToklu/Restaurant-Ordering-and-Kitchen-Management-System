package restaurant.order;

/** The order is being prepared. Only markReady() is allowed; it moves the order to Ready. ConcreteState in the State pattern. */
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
