package restaurant.order;

interface OrderState {
    OrderStatus status();

    default TransitionResult startPreparing(Order order) {
        return TransitionResult.INVALID_STATE;
    }

    default TransitionResult markReady(Order order) {
        return TransitionResult.INVALID_STATE;
    }

    default TransitionResult deliver(Order order) {
        return TransitionResult.INVALID_STATE;
    }
}
