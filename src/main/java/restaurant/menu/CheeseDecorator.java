package restaurant.menu;

import java.math.BigDecimal;

/** Adds cheese to a menu item. ConcreteDecorator in the Decorator pattern. */
public final class CheeseDecorator extends AddOnDecorator {
    public static final BigDecimal PRICE = new BigDecimal("30.00");

    public CheeseDecorator(MenuItem item) {
        super(item);
    }

    @Override
    protected String addOnName() {
        return "Cheese";
    }

    @Override
    protected BigDecimal addOnPrice() {
        return PRICE;
    }
}
