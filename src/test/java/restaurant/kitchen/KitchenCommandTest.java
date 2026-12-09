package restaurant.kitchen;

import restaurant.menu.MenuItem;
import restaurant.order.Order;
import restaurant.order.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class KitchenCommandTest {

    private KitchenQueue queue;
    private CommandInvoker invoker;

    @BeforeEach
    void setUp() {
        queue = new KitchenQueue();
        invoker = new CommandInvoker();
    }

    private Order createOrder() {
        MenuItem item = new MenuItem() {
            @Override
            public String getName() {
                return "Burger";
            }

            @Override
            public BigDecimal getPrice() {
                return new BigDecimal("125.00");
            }
        };

        return new Order(List.of(item));
    }

    @Test
    void submitOrderSuccessfully() {
        Order order = createOrder();

        CommandResult result = invoker.run(
            new SubmitOrderCommand(queue, order)
        );

        assertEquals(CommandStatus.SUCCESS, result.status());
        assertTrue(result.startedOrder().isEmpty());
        assertEquals(1, queue.size());
        assertEquals(OrderStatus.PLACED, order.getStatus());
    }

    @Test
    void startNextOrderSuccessfully() {
        Order order = createOrder();

        invoker.run(new SubmitOrderCommand(queue, order));

        CommandResult result = invoker.run(
            new StartNextOrderCommand(queue)
        );

        assertEquals(CommandStatus.SUCCESS, result.status());
        assertSame(order, result.startedOrder().orElseThrow());
        assertEquals(OrderStatus.PREPARING, order.getStatus());
        assertTrue(queue.isEmpty());
    }

    @Test
    void ordersFollowFIFO() {
        Order first = createOrder();
        Order second = createOrder();

        invoker.run(new SubmitOrderCommand(queue, first));
        invoker.run(new SubmitOrderCommand(queue, second));

        CommandResult result = invoker.run(
            new StartNextOrderCommand(queue)
        );

        assertSame(first, result.startedOrder().orElseThrow());
        assertEquals(OrderStatus.PREPARING, first.getStatus());
        assertEquals(OrderStatus.PLACED, second.getStatus());
        assertEquals(1, queue.size());
    }

    @Test
    void emptyQueueReturnsEmptyQueueStatus() {
        CommandResult result = invoker.run(
            new StartNextOrderCommand(queue)
        );

        assertEquals(CommandStatus.EMPTY_QUEUE, result.status());
        assertTrue(result.startedOrder().isEmpty());
    }

    @Test
    void invalidTransitionPreservesQueue() {
        Order first = createOrder();
        Order second = createOrder();

        first.startPreparing();

        invoker.run(new SubmitOrderCommand(queue, first));
        invoker.run(new SubmitOrderCommand(queue, second));

        CommandResult result = invoker.run(
            new StartNextOrderCommand(queue)
        );

        assertEquals(CommandStatus.INVALID_STATE, result.status());
        assertTrue(result.startedOrder().isEmpty());
        assertEquals(2, queue.size());
        assertEquals(OrderStatus.PREPARING, first.getStatus());
        assertEquals(OrderStatus.PLACED, second.getStatus());

        CommandResult retry = invoker.run(
            new StartNextOrderCommand(queue)
        );

        assertEquals(CommandStatus.INVALID_STATE, retry.status());
        assertEquals(2, queue.size());
    }

    @Test
    void secondOrderCanStartWhileFirstIsPreparing() {
        Order first = createOrder();
        Order second = createOrder();

        invoker.run(new SubmitOrderCommand(queue, first));
        invoker.run(new SubmitOrderCommand(queue, second));

        invoker.run(new StartNextOrderCommand(queue));

        CommandResult result = invoker.run(
            new StartNextOrderCommand(queue)
        );

        assertEquals(CommandStatus.SUCCESS, result.status());
        assertSame(second, result.startedOrder().orElseThrow());
        assertEquals(OrderStatus.PREPARING, first.getStatus());
        assertEquals(OrderStatus.PREPARING, second.getStatus());
        assertTrue(queue.isEmpty());
    }
}
