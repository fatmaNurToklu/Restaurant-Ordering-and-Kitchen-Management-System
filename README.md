# Restaurant Ordering and Kitchen Management System

A CSE351 Java console project for customizing menu items, submitting orders to a kitchen queue, and tracking orders through preparation and delivery.

Customers build an order from menu items, add cheese and sauces to any item, and submit it to the kitchen. Kitchen staff start orders in first-in, first-out (FIFO) order, mark them ready, and deliver them. Invalid actions, such as delivering an order that is still being prepared, are rejected without changing the order.

## Design patterns

| Pattern | Used for | Main classes |
|---|---|---|
| Decorator | Adding any combination of add-ons to a menu item | `MenuItem`, `AddOnDecorator`, `CheeseDecorator`, `SauceDecorator` |
| Builder | Assembling an order step by step | `OrderBuilder`, `Order` |
| State | The order lifecycle: Placed → Preparing → Ready → Delivered | `Order`, `OrderState` and its four states |
| Command | Submitting orders and starting the next order in the kitchen | `Command`, `SubmitOrderCommand`, `StartNextOrderCommand`, `CommandInvoker`, `KitchenQueue` |

The [Design Document](docs/Design_Document.md) explains each pattern, with the pattern mapping table, alternatives and trade-offs, UML class and sequence diagrams, and AI tool usage.

## Setup

Use JDK 17. The Maven Wrapper handles the Maven installation. On Windows, use `mvnw.cmd` in place of `./mvnw`.

## Build, test, and run

```sh
./mvnw package
./mvnw test
java -cp target/classes restaurant.Main
```

Application code lives in `src/main/java`. Place JUnit 5 tests in `src/test/java`.

## Using the application

The main menu leads to the **Customer** or **Kitchen** menu. Both share one kitchen queue.

- **Customer:** add items, choose add-ons for each item, and submit the order. The current order and its total are shown at the top of the menu. An empty order cannot be submitted.
- **Kitchen:** start the next waiting order, mark an active order ready, deliver it, or list active orders. The menu shows how many orders are waiting. An order leaves the waiting queue only after it moves to `Preparing`.

Selecting **Back** returns to the main menu. Unsubmitted customer orders and active kitchen orders are kept.

## Documentation

- [Design Document](docs/Design_Document.md): overview, patterns, UML diagrams, testing, and AI tool usage
- [B01 shared interfaces](docs/B01_Shared_Interfaces.md): the contracts between the menu, order, kitchen, and console modules
