package restaurant.order;

/** The order is placed. Only startPreparing() is allowed; it moves the order to Preparing. ConcreteState in the State pattern. */
final class PlacedState implements OrderState {
    @Override
    public OrderStatus status() {
        return OrderStatus.PLACED;
    }

    @Override
    public TransitionResult startPreparing(Order order) {
        return order.transitionTo(new PreparingState());
    }
}
