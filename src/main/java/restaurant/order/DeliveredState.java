package restaurant.order;

/** The order has been delivered. Final state: every action is rejected. ConcreteState in the State pattern. */
final class DeliveredState implements OrderState {
    @Override
    public OrderStatus status() {
        return OrderStatus.DELIVERED;
    }
}
