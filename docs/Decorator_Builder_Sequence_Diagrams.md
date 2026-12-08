# Decorator and Builder Sequence Diagrams

**CSE351 · Restaurant Ordering and Kitchen Management System**

## Decorator — calculating the name and price of an item with add-ons

The customer selects a Burger with cheese and BBQ sauce. Each decorator wraps the previous item, so a call travels inward to the base item, and each layer adds its own part on the way back.

```mermaid
sequenceDiagram
    participant C as Customer Console
    participant S as SauceDecorator (BBQ)
    participant Ch as CheeseDecorator
    participant B as BaseMenuItem (Burger)

    Note over C,B: item = new SauceDecorator(new CheeseDecorator(burger), SauceType.BBQ)

    C->>S: getName()
    S->>Ch: getName()
    Ch->>B: getName()
    B-->>Ch: "Burger"
    Ch-->>S: "Burger + Cheese"
    S-->>C: "Burger + Cheese + BBQ Sauce"

    C->>S: getPrice()
    S->>Ch: getPrice()
    Ch->>B: getPrice()
    B-->>Ch: 125.00
    Ch-->>S: 125.00 + 30.00 = 155.00
    S-->>C: 155.00 + 20.00 = 175.00
```

## Builder — creating an order

The customer console uses one builder for each order. Building an empty order is rejected before any command is sent to the kitchen.

```mermaid
sequenceDiagram
    participant C as Customer Console
    participant OB as OrderBuilder
    participant O as Order

    C->>OB: new OrderBuilder()

    opt [Customer submits before adding any item]
        C->>OB: build()
        OB-->>C: IllegalStateException
        Note over C: "Add at least one item before submitting the order"
    end

    C->>OB: addItem(burger + cheese + BBQ sauce)
    OB-->>C: same builder
    C->>OB: addItem(pizza)
    OB-->>C: same builder

    C->>OB: build()
    OB->>O: new Order(items)
    Note over O: Stores List.copyOf(items)<br/>Initial state is Placed
    O-->>OB: order
    OB-->>C: order

    Note over C: invoker.run(new SubmitOrderCommand(kitchenQueue, order))
```
