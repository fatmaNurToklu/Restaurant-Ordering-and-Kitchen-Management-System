package restaurant.order;

/** The lifecycle stage of an order, as seen outside the order package. */
public enum OrderStatus {
    PLACED,
    PREPARING,
    READY,
    DELIVERED
}
