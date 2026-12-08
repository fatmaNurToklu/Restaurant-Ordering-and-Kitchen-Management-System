package restaurant.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class AddOnDecoratorTest {
    private static final MenuItem BURGER = new BaseMenuItem("Burger", new BigDecimal("125.00"));

    @Test
    void plainItemKeepsItsNameAndPrice() {
        assertEquals("Burger", BURGER.getName());
        assertEquals(new BigDecimal("125.00"), BURGER.getPrice());
    }

    @Test
    void cheeseAndSauceCanBeAddedToTheSameItem() {
        MenuItem item = new SauceDecorator(new CheeseDecorator(BURGER), SauceType.BBQ);

        assertEquals("Burger + Cheese + BBQ Sauce", item.getName());
        assertEquals(new BigDecimal("175.00"), item.getPrice());
    }

    @Test
    void severalSaucesCanBeAddedToTheSameItem() {
        MenuItem item = new SauceDecorator(new SauceDecorator(BURGER, SauceType.KETCHUP), SauceType.MAYONNAISE);

        assertEquals("Burger + Ketchup + Mayonnaise", item.getName());
        assertEquals(new BigDecimal("145.00"), item.getPrice());
    }

    @Test
    void eachSauceTypeAddsItsOwnPrice() {
        for (SauceType sauce : SauceType.values()) {
            MenuItem item = new SauceDecorator(BURGER, sauce);

            assertEquals("Burger + " + sauce.displayName(), item.getName());
            assertEquals(BURGER.getPrice().add(sauce.price()), item.getPrice());
        }
    }

    @Test
    void priceIsBasePlusBothAddOns() {
        MenuItem item = new CheeseDecorator(new SauceDecorator(BURGER, SauceType.GARLIC));

        BigDecimal expected = BURGER.getPrice().add(CheeseDecorator.PRICE).add(SauceType.GARLIC.price());
        assertEquals(expected, item.getPrice());
    }

    @Test
    void decoratingLeavesTheWrappedItemUnchanged() {
        new CheeseDecorator(BURGER);

        assertEquals("Burger", BURGER.getName());
        assertEquals(new BigDecimal("125.00"), BURGER.getPrice());
    }

    @Test
    void rejectsInvalidItems() {
        assertThrows(NullPointerException.class, () -> new CheeseDecorator(null));
        assertThrows(NullPointerException.class, () -> new SauceDecorator(BURGER, null));
        assertThrows(IllegalArgumentException.class, () -> new BaseMenuItem(" ", BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class, () -> new BaseMenuItem("Tea", new BigDecimal("-1")));
    }
}
