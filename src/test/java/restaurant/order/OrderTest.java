package restaurant.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import restaurant.menu.MenuItem;

class OrderTest {
    private static final MenuItem ITEM = new MenuItem() {
        @Override
        public String getName() {
            return "Sample item";
        }

        @Override
        public BigDecimal getPrice() {
            return new BigDecimal("125.00");
        }
    };

    @Test
    void followsTheOrderLifecycle() {
        Order order = new Order(List.of(ITEM));

        assertEquals(OrderStatus.PLACED, order.getStatus());
        assertEquals(TransitionResult.SUCCESS, order.startPreparing());
        assertEquals(OrderStatus.PREPARING, order.getStatus());
        assertEquals(TransitionResult.SUCCESS, order.markReady());
        assertEquals(OrderStatus.READY, order.getStatus());
        assertEquals(TransitionResult.SUCCESS, order.deliver());
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void placedOrderCannotSkipPreparation() {
        Order order = new Order(List.of(ITEM));

        assertEquals(TransitionResult.INVALID_STATE, order.markReady());
        assertEquals(TransitionResult.INVALID_STATE, order.deliver());
        assertEquals(OrderStatus.PLACED, order.getStatus());
    }

    @Test
    void preparingOrderCannotBeDeliveredEarly() {
        Order order = new Order(List.of(ITEM));
        order.startPreparing();

        assertEquals(TransitionResult.INVALID_STATE, order.deliver());
        assertEquals(OrderStatus.PREPARING, order.getStatus());
        assertEquals(TransitionResult.INVALID_STATE, order.startPreparing());
        assertEquals(OrderStatus.PREPARING, order.getStatus());
        assertEquals(TransitionResult.SUCCESS, order.markReady());
        assertEquals(TransitionResult.SUCCESS, order.deliver());
    }

    @Test
    void readyOrderCanOnlyBeDelivered() {
        Order order = new Order(List.of(ITEM));
        order.startPreparing();
        order.markReady();

        assertEquals(TransitionResult.INVALID_STATE, order.startPreparing());
        assertEquals(TransitionResult.INVALID_STATE, order.markReady());
        assertEquals(OrderStatus.READY, order.getStatus());
    }

    @Test
    void deliveredOrderRejectsAllTransitions() {
        Order order = new Order(List.of(ITEM));
        order.startPreparing();
        order.markReady();
        order.deliver();

        assertEquals(TransitionResult.INVALID_STATE, order.startPreparing());
        assertEquals(TransitionResult.INVALID_STATE, order.markReady());
        assertEquals(TransitionResult.INVALID_STATE, order.deliver());
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void rejectsEmptyOrders() {
        assertThrows(IllegalArgumentException.class, () -> new Order(List.of()));
    }

    @Test
    void keepsAnUnmodifiableSnapshotOfItems() {
        List<MenuItem> selectedItems = new ArrayList<>(List.of(ITEM));
        Order order = new Order(selectedItems);

        selectedItems.clear();

        assertEquals(List.of(ITEM), order.getItems());
        assertThrows(UnsupportedOperationException.class, () -> order.getItems().clear());
    }
}
