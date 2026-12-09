# Design Document — Decorator and Builder

**CSE351 · Restaurant Ordering and Kitchen Management System**
**Author of this section:** Yaren (B02, B03, customer console in B06)

This section covers the two patterns that handle the customer side of the system: customizing menu items with add-ons (Decorator) and grouping selected items into an order (Builder). The sequence diagrams are in [Decorator_Builder_Sequence_Diagrams.md](Decorator_Builder_Sequence_Diagrams.md).

## Pattern Mapping Table

| Pattern | Problem it solves | Participant role | Class |
|---|---|---|---|
| Decorator (structural) | Customers can add any combination of add-ons to any menu item. The name and price must reflect every add-on. | Component | `MenuItem` |
| | | ConcreteComponent | `BaseMenuItem` (Burger, Pizza, Pasta in `Menu`) |
| | | Decorator | `AddOnDecorator` |
| | | ConcreteDecorator | `CheeseDecorator`, `SauceDecorator` (configured with a `SauceType`: Ketchup, Mayonnaise, BBQ, Garlic) |
| | | Client | `CustomerConsole` |
| Builder (creational) | An order is assembled step by step from a variable number of items. Creation must reject empty orders and produce an immutable result. | Builder | `OrderBuilder` |
| | | Product | `Order` |
| | | Director / Client | `CustomerConsole` |

## 1. Decorator

### Problem

A menu item can be served plain or with any combination of add-ons, for example a Burger with cheese, with sauce, or with both. The item's name must list every selected add-on, and its price must equal the base price plus the price of each add-on. New add-ons should be possible without changing existing item classes.

### How the pattern solves it

`MenuItem` is the common interface with `getName()` and `getPrice()`. `BaseMenuItem` represents a plain item. `AddOnDecorator` implements `MenuItem` and also holds a reference to another `MenuItem`. When `getName()` or `getPrice()` is called, the decorator first asks the wrapped item and then appends its own name or adds its own price:

```java
MenuItem item = new SauceDecorator(new CheeseDecorator(burger), SauceType.BBQ);
item.getName();   // "Burger + Cheese + BBQ Sauce"
item.getPrice();  // 125.00 + 30.00 + 20.00 = 175.00
```

Because a decorator is itself a `MenuItem`, decorators can be stacked in any order and any number. The rest of the system (the builder, `Order`, the kitchen) sees only `MenuItem` and does not know whether an item is plain or decorated.

`AddOnDecorator` makes `getName()` and `getPrice()` final. Concrete decorators supply only `addOnName()` and `addOnPrice()`. This keeps the combination rule in one place, so every add-on follows the same rule. Adding a new add-on means writing one small subclass.

Sauces vary only in name and price, so they share one decorator class. `SauceDecorator` takes a `SauceType` enum value (Ketchup, Mayonnaise, BBQ Sauce, Garlic Sauce). A new sauce is one more enum constant and needs no new class. Several sauces can be added to one item by wrapping it several times, for example ketchup and mayonnaise. Cheese has its own decorator class because it is a different kind of add-on.

### Design decisions

- **`BigDecimal` for prices.** Prices are in Turkish lira and are created from strings (`new BigDecimal("125.00")`). This avoids the rounding errors of `double`. Decorators combine prices with `.add()`.
- **Immutability.** Items and decorators have only `final` fields. Wrapping an item creates a new object and leaves the original unchanged. The same `Burger` instance can therefore be shared by many orders.
- **Validation.** Null items, blank names, and negative prices are rejected in the constructor.

### Alternatives considered

| Alternative | Why it was not chosen |
|---|---|
| A subclass for each combination (`BurgerWithCheese`, `BurgerWithCheeseAndSauce`, …) | The number of classes grows exponentially with the number of add-ons and base items. |
| A separate decorator class per sauce (`KetchupDecorator`, `BbqDecorator`, …) | Sauces differ only in data, not behavior. One class with a `SauceType` avoids near-duplicate classes. |
| Boolean flags on the item (`hasCheese`, `hasSauce`) | Every new add-on requires editing the item class and its price and name logic, which violates the Open/Closed Principle. |
| A list of add-ons stored inside the item | Workable, but the item would have to know how to combine every add-on. The Decorator keeps each add-on's behavior in its own class. |

### Trade-offs

- **Benefits:** add-ons can be combined freely at runtime. New add-ons need no changes to existing classes. Each class has a single responsibility.
- **Costs:** the design has more small classes. A decorated item is a chain of objects, which adds indirection and makes debugging slightly harder. The add-on order affects the displayed name ("Burger + Cheese + Ketchup" versus "Burger + Ketchup + Cheese"), although the price is the same.

## 2. Builder

### Problem

A customer selects items one at a time, possibly with add-ons, and submits them together as a single order. The order must contain at least one item. Once submitted, it must not change even if the selection screen is used again.

### How the pattern solves it

`OrderBuilder` collects items through `addItem(MenuItem)`, which returns the same builder so calls can be chained. `build()` creates the `Order`:

```java
Order order = new OrderBuilder()
        .addItem(new SauceDecorator(new CheeseDecorator(burger), SauceType.BBQ))
        .addItem(pizza)
        .build();
```

- `build()` throws `IllegalStateException` if no items were added. The customer console catches it, displays “Add at least one item before submitting the order,” and returns to item selection without submitting anything.
- `Order` stores a snapshot made with `List.copyOf(items)`. Items added to the builder after `build()` do not affect an order that has already been built.
- Every new order starts in the `Placed` state (handled by the State pattern in `Order`).

### Simplified form of the pattern

The GoF Builder uses an abstract Builder, one or more ConcreteBuilders, and a Director. This system has only one kind of product, an order, which is always built the same way. A single concrete `OrderBuilder` with a fluent interface is therefore sufficient. `CustomerConsole` acts as the Director: it decides which items to add, based on the user's input, and when to call `build()`. After a successful submission it creates a new `OrderBuilder` for the next order. If different kinds of orders were needed later, such as takeaway orders or table orders with different validation, a `Builder` interface could be extracted without changing the console's code.

### Alternatives considered

| Alternative | Why it was not chosen |
|---|---|
| Calling `new Order(list)` directly from the console | The console would manage the temporary list and the empty-order check, mixing user interface code with domain rules. |
| A mutable `Order` with `addItem()` | An order could change after being sent to the kitchen, and it would exist before it is valid (empty). |
| A static factory method `Order.of(items...)` | This works when all items are known at once, but the console receives them one at a time. |

### Trade-offs

- **Benefits:** step-by-step assembly matches how the customer selects items. Validation happens in one place. The resulting `Order` is valid and its item list is immutable from the start.
- **Costs:** the design adds one more class. The two empty-order checks are deliberate: the builder throws `IllegalStateException` for the user flow, and the `Order` constructor throws `IllegalArgumentException` when it is called directly. The builder must not be reused across orders; the team rule is one builder per order.

## 3. How the Two Patterns Work Together

The Decorator produces the customized `MenuItem` objects, and the Builder collects them into an `Order`. The builder depends only on the `MenuItem` interface, so it accepts plain and decorated items alike. The resulting order is then submitted to the kitchen through `SubmitOrderCommand` (Command pattern). Its lifecycle is managed by the State pattern.

## 4. Customer Console

`CustomerConsole` connects the two patterns to the kitchen. The customer chooses a base item from `Menu`, then adds cheese or any sauce as many times as wanted; each choice wraps the item in another decorator, and the current name and price are shown after each step. The finished item is passed to `OrderBuilder.addItem()`. On **Submit order**, the console calls `build()`. If it throws `IllegalStateException`, the console shows “Add at least one item before submitting the order.” and returns to item selection. Otherwise it runs `invoker.run(new SubmitOrderCommand(kitchenQueue, order))` and shows the order total. Selecting **Back** returns to the main menu and keeps an unsubmitted order.

## 5. Testing

| Test class | What it verifies |
|---|---|
| `AddOnDecoratorTest` | Cheese and sauce on the same item; several sauces on one item; every sauce type adds its own price; the name lists both add-ons; the price is the base price plus both add-ons; the wrapped item is unchanged; invalid input is rejected |
| `CustomerConsoleTest` | The full customer flow with scripted input: an item with add-ons plus a plain item becomes one submitted order; empty orders are not submitted; a new order starts after each submission; orders are queued in submission order; invalid input is ignored |
| `OrderBuilderTest` | Multiple items in one order; the new order starts in `Placed`; `addItem` returns the same builder; empty and null input is rejected; later selections do not change a built order |

Run with `./mvnw test`.

## 6. AI Tool Usage (this section)

Claude (Anthropic) was used through Claude Code to help:

- implement the Decorator and Builder classes, the customer console, and their unit tests, following the team's B01 interface agreement;
- draft the sequence diagrams and this document section.

All code and text were reviewed and can be explained by the author.
