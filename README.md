# Restaurant Ordering and Kitchen Management System

A CSE351 Java console project for customizing menu items, submitting orders to a kitchen queue, and tracking orders through preparation and delivery.

## Setup

Use JDK 17. The Maven Wrapper handles the Maven installation. On Windows, use `mvnw.cmd` in place of `./mvnw`.

## Build, test, and run

```sh
./mvnw package
./mvnw test
java -cp target/classes restaurant.Main
```

Application code lives in `src/main/java`. Place JUnit 5 tests in `src/test/java`.

The [B01 shared interfaces](docs/B01_Shared_Interfaces.md) describe the contracts between the menu, order, kitchen, and console modules.

## Kitchen Management

The kitchen module uses the Command Pattern to submit
orders and start order preparation.

KitchenQueue follows FIFO (First In, First Out).
An order is removed from the waiting queue only after
a successful transition to PREPARING.

The KitchenConsole supports starting orders, displaying
active orders, marking orders ready, and delivering orders.

### Command Pattern Documentation

- [Design Document](docs/CommandDesignDocument.md)
- [Sequence Diagrams](docs/CommandSequenceDiagrams.md)
- [UML Class Diagram](docs/CommandClassDiagram.md)
