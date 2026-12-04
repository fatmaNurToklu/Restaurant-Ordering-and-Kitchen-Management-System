package restaurant.order;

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
