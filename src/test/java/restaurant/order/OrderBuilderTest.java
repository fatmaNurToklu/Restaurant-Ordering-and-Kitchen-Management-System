package restaurant.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import restaurant.menu.BaseMenuItem;
import restaurant.menu.CheeseDecorator;
import restaurant.menu.MenuItem;
import restaurant.menu.SauceDecorator;
import restaurant.menu.SauceType;

class OrderBuilderTest {
    private static final MenuItem BURGER = new BaseMenuItem("Burger", new BigDecimal("125.00"));
    private static final MenuItem PIZZA = new BaseMenuItem("Pizza", new BigDecimal("180.00"));

    @Test
    void groupsMultipleItemsIntoOneOrder() {
        MenuItem burgerWithAddOns = new SauceDecorator(new CheeseDecorator(BURGER), SauceType.BBQ);

        Order order = new OrderBuilder()
                .addItem(burgerWithAddOns)
                .addItem(PIZZA)
                .build();

        assertEquals(List.of(burgerWithAddOns, PIZZA), order.getItems());
        assertEquals(OrderStatus.PLACED, order.getStatus());
    }

    @Test
    void addItemReturnsTheSameBuilder() {
        OrderBuilder builder = new OrderBuilder();

        assertSame(builder, builder.addItem(BURGER));
    }

    @Test
    void rejectsEmptyOrders() {
        assertThrows(IllegalStateException.class, () -> new OrderBuilder().build());
    }

    @Test
    void rejectsNullItems() {
        assertThrows(NullPointerException.class, () -> new OrderBuilder().addItem(null));
    }

    @Test
    void laterSelectionsDoNotChangeABuiltOrder() {
        OrderBuilder builder = new OrderBuilder().addItem(BURGER);
        Order order = builder.build();

        builder.addItem(PIZZA);

        assertEquals(List.of(BURGER), order.getItems());
    }
}
