package restaurant.order;

/**
 * A stage of the order lifecycle. State in the State pattern.
 * Every action is rejected by default; each concrete state overrides only the
 * action it allows, so a rejected action never changes the state.
 */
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
