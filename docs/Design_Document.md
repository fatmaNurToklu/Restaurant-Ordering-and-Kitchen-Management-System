# Design Document

**CSE351 Design Patterns · Term Project**
**Restaurant Ordering and Kitchen Management System**
**Team:** Yaren (Decorator, Builder, customer console) · Nur (State, main menu integration) · Nour (Command, kitchen queue, kitchen console)

## Contents

1. [Project Overview](#1-project-overview)
2. [Functional Requirements and User Interactions](#2-functional-requirements-and-user-interactions)
3. [Architecture](#3-architecture)
4. [Pattern Mapping Table](#4-pattern-mapping-table)
5. [Decorator](#5-decorator)
6. [Builder](#6-builder)
7. [State](#7-state)
8. [Command](#8-command)
9. [UML Class Diagram](#9-uml-class-diagram)
10. [Testing](#10-testing)
11. [AI Tool Usage](#11-ai-tool-usage)

## 1. Project Overview

In a busy restaurant, the same menu item is often ordered in many variations. Orders must reach the kitchen in the order they were placed, and staff need to know at a glance whether each order is still waiting, being prepared, ready, or already delivered. Mistakes such as delivering an order before it is ready, or losing track of which order comes next, slow service down.

This project is a Java console application that models that workflow. A customer builds an order from menu items, customizes each item with add-ons such as cheese and different sauces, and submits it to the kitchen. Kitchen staff start orders in first-in, first-out order, mark them ready, and deliver them. The system enforces the order lifecycle and rejects invalid actions, such as an early delivery, without changing the order.

The project uses four design patterns, one for each part of the problem:

| Concern | Pattern | Category |
|---|---|---|
| Customizing menu items with any combination of add-ons | Decorator | Structural |
| Assembling an order step by step from the customer's selections | Builder | Creational |
| Managing the order lifecycle: Placed → Preparing → Ready → Delivered | State | Behavioral |
| Submitting orders to the kitchen queue and starting the next order | Command | Behavioral |

**Technology:** Java 17, Maven (through the Maven Wrapper), JUnit 5. The user interface is a command-line console. Build and run instructions are in the [README](../README.md).

## 2. Functional Requirements and User Interactions

The application starts with a main menu that leads to the customer side or the kitchen side. Both sides share one kitchen queue, so an order submitted by a customer is immediately visible to the kitchen.

```
===== MAIN MENU =====
1. Customer
2. Kitchen
0. Exit
```

**Customer menu**

| Action | Behavior |
|---|---|
| Add item | Choose a base item (Burger 125.00 TL, Pizza 180.00 TL, Pasta 150.00 TL), then add any number of add-ons: Cheese (+30.00), Ketchup (+10.00), Mayonnaise (+10.00), BBQ Sauce (+20.00), Garlic Sauce (+15.00). The current name and price are shown after every add-on. |
| Submit order | Sends the order to the kitchen queue and shows its total. An empty order is rejected with “Add at least one item before submitting the order.” |
| Back | Returns to the main menu. An order that has not been submitted is kept. |

The current order and its running total are shown at the top of the customer menu.

**Kitchen menu**

| Action | Behavior |
|---|---|
| Start next order | Starts the order at the front of the queue. It moves to `Preparing` and joins the list of active orders. If the queue is empty, “No waiting orders.” is shown. |
| Mark order ready | The user selects an active order. Only a `Preparing` order can become `Ready`. |
| Deliver order | The user selects an active order. Only a `Ready` order can be delivered. A delivered order leaves the active list. An early delivery is rejected, and the order keeps its state. |
| Show active orders | Lists active orders with their status and items. |
| Back | Returns to the main menu. Active orders are kept. |

The kitchen menu always shows the number of waiting orders. Invalid menu input is reported and ignored.

### End-to-end scenario

1. A customer submits a Burger with cheese and BBQ sauce (175.00 TL), followed by a plain Burger (125.00 TL).
2. The kitchen starts the next order. The first order moves to `Preparing`; the second stays in the queue as `Placed`.
3. The kitchen tries to deliver the first order. The request is rejected, and the order stays in `Preparing`.
4. The kitchen marks the first order ready and delivers it, then starts the second order.

`MainTest` runs this scenario automatically through the application's entry point.

## 3. Architecture

The code is organized into four packages under `restaurant`:

| Package | Responsibility | Main classes |
|---|---|---|
| `menu` | Menu items and add-ons | `MenuItem`, `BaseMenuItem`, `AddOnDecorator`, `CheeseDecorator`, `SauceDecorator`, `SauceType`, `Menu` |
| `order` | Order creation and lifecycle | `OrderBuilder`, `Order`, `OrderState` and its four states, `OrderStatus`, `TransitionResult` |
| `kitchen` | Kitchen queue and commands | `KitchenQueue`, `Command`, `SubmitOrderCommand`, `StartNextOrderCommand`, `CommandInvoker`, `CommandResult`, `CommandStatus` |
| `console` | User interaction | `CustomerConsole`, `KitchenConsole` |

`Main` creates one `Scanner`, one `KitchenQueue`, and one `CommandInvoker`, and passes them to both consoles. It reuses the same `KitchenConsole` instance, so active orders remain available after returning to the main menu.

**Domain classes enforce business rules; the consoles turn results into messages.** Domain classes never print. State transitions and kitchen commands report their outcome as result values instead of exceptions: `TransitionResult` (`SUCCESS`, `INVALID_STATE`) for state transitions and `CommandResult` (`SUCCESS`, `EMPTY_QUEUE`, `INVALID_STATE`, plus the started order) for kitchen commands. This keeps the rules testable without a console.

**How the patterns work together.** The Decorator produces customized `MenuItem` objects. The Builder collects them into an immutable `Order`, which starts in the `Placed` state. The customer console submits the order through `SubmitOrderCommand`. The kitchen console runs `StartNextOrderCommand`. Its receiver, `KitchenQueue`, asks the order to start preparing, and the order's current State object decides whether that is allowed.

**Prices** are `BigDecimal` values in Turkish lira, created from strings such as `new BigDecimal("125.00")`, which avoids the rounding errors of `double`.

## 4. Pattern Mapping Table

| Pattern | Problem it solves | Participant role | Class(es) |
|---|---|---|---|
| **Decorator** | Any combination of add-ons on any item; the name and price must include every add-on, and new add-ons must not require changes to existing items. | Component | `MenuItem` |
| | | ConcreteComponent | `BaseMenuItem` |
| | | Decorator | `AddOnDecorator` |
| | | ConcreteDecorator | `CheeseDecorator`, `SauceDecorator` (with `SauceType`) |
| | | Client | `CustomerConsole` |
| **Builder** | An order is assembled one item at a time; empty orders must be rejected, and the finished order must not change. | Builder | `OrderBuilder` |
| | | Product | `Order` |
| | | Director | `CustomerConsole` |
| **State** | The order must follow Placed → Preparing → Ready → Delivered; invalid actions must be rejected without changing the current state. | Context | `Order` |
| | | State | `OrderState` |
| | | ConcreteState | `PlacedState`, `PreparingState`, `ReadyState`, `DeliveredState` |
| **Command** | The consoles must trigger kitchen operations without being coupled to how the queue performs them. | Command | `Command` |
| | | ConcreteCommand | `SubmitOrderCommand`, `StartNextOrderCommand` |
| | | Invoker | `CommandInvoker` |
| | | Receiver | `KitchenQueue` |
| | | Client | `CustomerConsole`, `KitchenConsole` |

## 5. Decorator

*Structural pattern · Yaren*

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

`AddOnDecorator` makes `getName()` and `getPrice()` final. Concrete decorators supply only `addOnName()` and `addOnPrice()`. This keeps the combination rule in one place, so every add-on follows the same rule. Adding a new kind of add-on means writing one small subclass.

Sauces vary only in name and price, so they share one decorator class. `SauceDecorator` takes a `SauceType` enum value (Ketchup, Mayonnaise, BBQ Sauce, Garlic Sauce). A new sauce is one more enum constant and needs no new class. Several sauces can be added to one item by wrapping it several times. Cheese has its own decorator class because it is a different kind of add-on.

Items and decorators are immutable: wrapping an item creates a new object and leaves the original unchanged, so the same base item can be shared by many orders. Null items, blank names, and negative prices are rejected in the constructors.

### Sequence diagram

The customer selects a Burger with cheese and BBQ sauce. A call travels inward to the base item, and each layer adds its own part on the way back.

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

## 6. Builder

*Creational pattern · Yaren*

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

- `build()` throws `IllegalStateException` if no items were added. `CustomerConsole` catches it, displays “Add at least one item before submitting the order,” and returns to item selection without submitting anything.
- `Order` stores a snapshot made with `List.copyOf(items)`. Items added to the builder after `build()` do not affect an order that has already been built.
- Every new order starts in the `Placed` state.

**Simplified form of the pattern.** The GoF Builder uses an abstract Builder, one or more ConcreteBuilders, and a Director. This system has only one kind of product, an order, which is always built the same way, so a single concrete `OrderBuilder` with a fluent interface is sufficient. `CustomerConsole` acts as the Director: it decides which items to add, based on the user's input, and when to call `build()`. After a successful submission it creates a new `OrderBuilder` for the next order. If different kinds of orders were needed later, such as takeaway orders with different validation, a `Builder` interface could be extracted without changing the console's code.

### Sequence diagram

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

### Alternatives considered

| Alternative | Why it was not chosen |
|---|---|
| Calling `new Order(list)` directly from the console | The console would manage the temporary list and the empty-order check, mixing user interface code with domain rules. |
| A mutable `Order` with `addItem()` | An order could change after being sent to the kitchen, and it would exist before it is valid (empty). |
| A static factory method `Order.of(items...)` | This works when all items are known at once, but the console receives them one at a time. |

### Trade-offs

- **Benefits:** step-by-step assembly matches how the customer selects items. Validation happens in one place. The resulting `Order` is valid, and its item list is immutable from the start.
- **Costs:** the design adds one more class. The two empty-order checks are deliberate: the builder throws `IllegalStateException` for the user flow, and the `Order` constructor throws `IllegalArgumentException` when it is called directly. A builder must not be reused across orders; the rule is one builder per order.

## 7. State

*Behavioral pattern · Nur*

### Problem

An order starts in `Placed` and advances through `Preparing`, `Ready`, and `Delivered`. The kitchen must reject actions that skip or repeat a step. An early delivery attempt must leave the order in `Preparing`, so it can still be marked ready and delivered later.

### How the pattern solves it

`Order` delegates `startPreparing()`, `markReady()`, and `deliver()` to its current `OrderState`. The interface defaults to returning `INVALID_STATE`. Each concrete state overrides only the action it permits and calls `Order.transitionTo(...)` to install the next state and return `SUCCESS`:

| State | Allowed action | Next state |
|---|---|---|
| `PlacedState` | `startPreparing()` | `PreparingState` |
| `PreparingState` | `markReady()` | `ReadyState` |
| `ReadyState` | `deliver()` | `DeliveredState` |
| `DeliveredState` | none | — |

`DeliveredState` uses the default rejection for all three actions. A rejected action returns `INVALID_STATE` and leaves the state unchanged. The state classes and `transitionTo()` are package-private, so only state objects can change an order's state. Other packages see only `OrderStatus` and `TransitionResult`.

`KitchenQueue` calls `startPreparing()` on the order at the front of the queue and removes it only after `SUCCESS`. `KitchenConsole` calls `markReady()` and `deliver()` on the active order selected by the user, and removes an order from its active list after a successful delivery.

### Sequence diagram

The order is started from the queue, an early delivery is rejected, and the order is then marked ready and delivered.

```mermaid
sequenceDiagram
    participant Queue as KitchenQueue
    participant Console as KitchenConsole
    participant Order
    participant Placed as PlacedState
    participant Preparing as PreparingState
    participant Ready as ReadyState

    Note over Order,Placed: A new order starts in Placed
    Queue->>Order: startPreparing()
    Order->>Placed: startPreparing(order)
    Placed->>Order: transitionTo(new PreparingState())
    Order-->>Placed: SUCCESS
    Placed-->>Order: SUCCESS
    Order-->>Queue: SUCCESS
    Note over Queue: Remove the order from the waiting queue

    Console->>Order: deliver()
    Order->>Preparing: deliver(order)
    Preparing-->>Order: INVALID_STATE
    Order-->>Console: INVALID_STATE
    Note over Order: Status remains Preparing

    Console->>Order: markReady()
    Order->>Preparing: markReady(order)
    Preparing->>Order: transitionTo(new ReadyState())
    Order-->>Preparing: SUCCESS
    Preparing-->>Order: SUCCESS
    Order-->>Console: SUCCESS

    Console->>Order: deliver()
    Order->>Ready: deliver(order)
    Ready->>Order: transitionTo(new DeliveredState())
    Order-->>Ready: SUCCESS
    Ready-->>Order: SUCCESS
    Order-->>Console: SUCCESS
    Note over Console: Remove the delivered order from the active list
```

### Alternatives considered

| Alternative | Why it was not chosen |
|---|---|
| Store only an `OrderStatus` enum and use a `switch` in each action | Every action would repeat the same status checks, and adding a state would require editing all of them. |
| A table of allowed transitions | Captures the current lifecycle in fewer classes, but separates each action's behavior from the state that permits it. |

State keeps each action's behavior with the state that permits it, so the three operations on `Order` share the same delegation structure.

### Trade-offs

- **Benefits:** the lifecycle rules live in the states, not in conditionals spread across `Order` and the consoles. Invalid actions are rejected by default, so a new state allows only what it explicitly overrides. Rejected actions cannot change the state.
- **Costs:** four concrete classes and an interface for a short lifecycle. Reading the full lifecycle requires following the transitions across those classes.

## 8. Command

*Behavioral pattern · Nour*

### Problem

The system must support different kitchen operations, including submitting orders and starting order preparation. If the consoles performed these operations directly, they would be tightly coupled to the kitchen management logic.

### How the pattern solves it

Each operation is encapsulated in a separate command object. A console creates a command and passes it to `CommandInvoker`, which executes it without knowing its implementation. Each concrete command delegates its operation to the receiver, `KitchenQueue`:

- `SubmitOrderCommand` adds an order to the queue. The customer console runs it with `invoker.run(new SubmitOrderCommand(kitchenQueue, order))`.
- `StartNextOrderCommand` starts the order at the front of the queue. The kitchen console runs it and adds the started order to its active orders.

Every command returns a `CommandResult` with a `CommandStatus` (`SUCCESS`, `EMPTY_QUEUE`, or `INVALID_STATE`). `startedOrder()` returns the started `Order` only for a successful `StartNextOrderCommand`; otherwise it returns `Optional.empty()`.

**Kitchen queue.** `KitchenQueue` uses an `ArrayDeque` to implement first-in, first-out (FIFO) order. It reads the first order with `peek()` and calls `startPreparing()` on it. The order is removed with `poll()` only if the transition succeeds. A rejected transition leaves the queue unchanged, and an empty queue yields `EMPTY_QUEUE`. `KitchenQueue` never changes an order's state directly; it delegates the transition to `Order`, and the State pattern decides whether it is allowed. A second order can be started before the first is delivered; FIFO governs the order in which preparation starts.

### Sequence diagrams

**Submitting an order**

```mermaid
sequenceDiagram
    participant C as CustomerConsole
    participant I as CommandInvoker
    participant S as SubmitOrderCommand
    participant K as KitchenQueue

    C->>I: run(command)
    I->>S: execute()
    S->>K: submitOrder(order)
    K->>K: orders.offer(order)
    K-->>S: CommandResult(SUCCESS, null)
    S-->>I: CommandResult
    I-->>C: CommandResult
```

**Starting the next order**

```mermaid
sequenceDiagram
    participant C as KitchenConsole
    participant I as CommandInvoker
    participant S as StartNextOrderCommand
    participant K as KitchenQueue
    participant O as Order

    C->>I: run(command)
    I->>S: execute()
    S->>K: startNextOrder()
    K->>K: orders.peek()

    alt Queue is empty
        K-->>S: EMPTY_QUEUE
    else Order exists
        K->>O: startPreparing()
        O-->>K: TransitionResult

        alt SUCCESS
            K->>K: orders.poll()
            K-->>S: SUCCESS + Order
        else INVALID_STATE
            K-->>S: INVALID_STATE
        end
    end

    S-->>I: CommandResult
    I-->>C: CommandResult

    opt SUCCESS
        C->>C: activeOrders.add(order)
    end
```

### Alternatives considered

| Alternative | Why it was not chosen |
|---|---|
| Calling `KitchenQueue` methods directly from the consoles | Requires fewer classes, but couples the consoles more closely to kitchen operations. |
| Strategy pattern | Strategy focuses on interchangeable algorithms, while Command represents executable requests. |

The Command pattern separates the consoles from kitchen operations, gives every operation the same execution interface, and allows new commands to be added without modifying `CommandInvoker`. It also makes each operation easy to test on its own.

### Trade-offs

- **Benefits:** separation of responsibilities, reduced coupling, consistent execution of all operations, extensibility, and easier unit testing.
- **Costs:** additional classes and interfaces, more structural complexity, and an extra level of indirection for simple operations.

## 9. UML Class Diagram

The diagram shows the overall structure of the system, grouped by package. Private helper methods are omitted; fields, constructors, and public, protected, and package-private members are shown.

```mermaid
classDiagram
    direction TB

    namespace menu {
        class MenuItem {
            <<interface>>
            +getName() String
            +getPrice() BigDecimal
        }
        class BaseMenuItem {
            -String name
            -BigDecimal price
            +BaseMenuItem(String name, BigDecimal price)
            +getName() String
            +getPrice() BigDecimal
        }
        class AddOnDecorator {
            <<abstract>>
            -MenuItem item
            #AddOnDecorator(MenuItem item)
            +getName() String
            +getPrice() BigDecimal
            #addOnName()* String
            #addOnPrice()* BigDecimal
        }
        class CheeseDecorator {
            +BigDecimal PRICE$
            +CheeseDecorator(MenuItem item)
            #addOnName() String
            #addOnPrice() BigDecimal
        }
        class SauceDecorator {
            -SauceType sauce
            +SauceDecorator(MenuItem item, SauceType sauce)
            #addOnName() String
            #addOnPrice() BigDecimal
        }
        class SauceType {
            <<enumeration>>
            KETCHUP
            MAYONNAISE
            BBQ
            GARLIC
            -String displayName
            -BigDecimal price
            +displayName() String
            +price() BigDecimal
        }
        class Menu {
            -List~MenuItem~ BASE_ITEMS$
            +baseItems()$ List~MenuItem~
        }
    }

    namespace order {
        class OrderBuilder {
            -List~MenuItem~ items
            +addItem(MenuItem item) OrderBuilder
            +build() Order
        }
        class Order {
            -List~MenuItem~ items
            -OrderState state
            +Order(List~MenuItem~ items)
            +getItems() List~MenuItem~
            +getStatus() OrderStatus
            +startPreparing() TransitionResult
            +markReady() TransitionResult
            +deliver() TransitionResult
            ~transitionTo(OrderState next) TransitionResult
        }
        class OrderState {
            <<interface>>
            +status() OrderStatus
            +startPreparing(Order order) TransitionResult
            +markReady(Order order) TransitionResult
            +deliver(Order order) TransitionResult
        }
        class PlacedState {
            +status() OrderStatus
            +startPreparing(Order order) TransitionResult
        }
        class PreparingState {
            +status() OrderStatus
            +markReady(Order order) TransitionResult
        }
        class ReadyState {
            +status() OrderStatus
            +deliver(Order order) TransitionResult
        }
        class DeliveredState {
            +status() OrderStatus
        }
        class OrderStatus {
            <<enumeration>>
            PLACED
            PREPARING
            READY
            DELIVERED
        }
        class TransitionResult {
            <<enumeration>>
            SUCCESS
            INVALID_STATE
        }
    }

    namespace kitchen {
        class Command {
            <<interface>>
            +execute() CommandResult
        }
        class SubmitOrderCommand {
            -KitchenQueue kitchenQueue
            -Order order
            +SubmitOrderCommand(KitchenQueue kitchenQueue, Order order)
            +execute() CommandResult
        }
        class StartNextOrderCommand {
            -KitchenQueue kitchenQueue
            +StartNextOrderCommand(KitchenQueue kitchenQueue)
            +execute() CommandResult
        }
        class CommandInvoker {
            +run(Command command) CommandResult
        }
        class KitchenQueue {
            -Queue~Order~ orders
            +submitOrder(Order order) CommandResult
            +startNextOrder() CommandResult
            +size() int
            +isEmpty() boolean
        }
        class CommandResult {
            -CommandStatus status
            -Order startedOrder
            +CommandResult(CommandStatus status, Order startedOrder)
            +status() CommandStatus
            +startedOrder() Optional~Order~
        }
        class CommandStatus {
            <<enumeration>>
            SUCCESS
            EMPTY_QUEUE
            INVALID_STATE
        }
    }

    namespace console {
        class CustomerConsole {
            -Scanner scanner
            -KitchenQueue kitchenQueue
            -CommandInvoker invoker
            -OrderBuilder builder
            -List~MenuItem~ currentItems
            +CustomerConsole(Scanner scanner, KitchenQueue kitchenQueue, CommandInvoker invoker)
            +run() void
        }
        class KitchenConsole {
            -Scanner scanner
            -KitchenQueue kitchenQueue
            -CommandInvoker invoker
            -List~Order~ activeOrders
            +KitchenConsole(Scanner scanner, KitchenQueue kitchenQueue, CommandInvoker invoker)
            +run() void
        }
    }

    class Main {
        +main(args)$ void
    }

    %% Decorator
    MenuItem <|.. BaseMenuItem
    MenuItem <|.. AddOnDecorator
    AddOnDecorator o-- "1" MenuItem : wraps
    AddOnDecorator <|-- CheeseDecorator
    AddOnDecorator <|-- SauceDecorator
    SauceDecorator --> SauceType
    Menu --> "*" BaseMenuItem : offers

    %% Builder
    OrderBuilder o-- "*" MenuItem : collects
    OrderBuilder ..> Order : creates

    %% State
    Order o-- "1..*" MenuItem : items
    Order *-- "1" OrderState : current state
    OrderState <|.. PlacedState
    OrderState <|.. PreparingState
    OrderState <|.. ReadyState
    OrderState <|.. DeliveredState
    OrderState ..> OrderStatus
    Order ..> TransitionResult

    %% Command
    Command <|.. SubmitOrderCommand
    Command <|.. StartNextOrderCommand
    CommandInvoker ..> Command : runs
    Command ..> CommandResult
    SubmitOrderCommand --> KitchenQueue : receiver
    SubmitOrderCommand --> Order
    StartNextOrderCommand --> KitchenQueue : receiver
    KitchenQueue o-- "*" Order : FIFO
    KitchenQueue ..> CommandResult : returns
    CommandResult --> CommandStatus
    CommandResult --> "0..1" Order : startedOrder

    %% Console
    CustomerConsole --> KitchenQueue
    CustomerConsole --> CommandInvoker
    CustomerConsole --> OrderBuilder : director
    CustomerConsole ..> Menu
    CustomerConsole ..> CheeseDecorator
    CustomerConsole ..> SauceDecorator
    CustomerConsole ..> SauceType
    CustomerConsole ..> SubmitOrderCommand
    KitchenConsole --> KitchenQueue
    KitchenConsole --> CommandInvoker
    KitchenConsole o-- "*" Order : activeOrders
    KitchenConsole ..> StartNextOrderCommand
    Main ..> CustomerConsole : creates
    Main ..> KitchenConsole : creates
```

**Notes**

- `OrderState` and the four concrete state classes are package-private. `Order.transitionTo()` is package-private (`~`), so only state objects can change an order's state.
- The three transition methods of `OrderState` are `default` methods that return `INVALID_STATE`. Each concrete state overrides only the transition it allows.
- `getName()` and `getPrice()` in `AddOnDecorator` are `final`, so every add-on combines names and prices the same way.
- `Main` creates the consoles as local variables in `main()`, so its relationships to them are dependencies (`..>`) rather than associations.

## 10. Testing

The project has 33 JUnit 5 tests. Run them with `./mvnw test`.

| Test class | Tests | What it verifies |
|---|---|---|
| `AddOnDecoratorTest` | 7 | Decorator: name and total price with cheese and sauces, several sauces on one item, every sauce type, the wrapped item stays unchanged, invalid input is rejected |
| `OrderBuilderTest` | 5 | Builder: several items in one order, a new order starts in `Placed`, `addItem` returns the same builder, empty and null input is rejected, later selections do not change a built order |
| `OrderTest` | 7 | State: the full lifecycle, every invalid action in every state is rejected and preserves the state, empty orders are rejected, the item list is an unmodifiable snapshot |
| `KitchenCommandTest` | 6 | Command and queue: both commands through the invoker, FIFO order, empty queue, a rejected transition keeps the order at the front, a second order can start while the first is `Preparing` |
| `CustomerConsoleTest` | 7 | Customer console with scripted input: an item with add-ons plus a plain item becomes one order, empty orders are not submitted, a new order starts after each submission, invalid input is ignored |
| `MainTest` | 1 | End to end through `Main`: the demo scenario across both consoles, including the rejected early delivery and active orders surviving a return to the main menu |

## 11. AI Tool Usage

AI tools were used as support. Each member reviewed the code and text produced for their part and can explain it.

| Member | Tool | Purpose |
|---|---|---|
| Yaren | Claude (Anthropic), through Claude Code | Implementing the Decorator and Builder classes, the customer console, and their unit tests, following the team's interface agreement; drafting the Decorator and Builder sequence diagrams, the team class diagram, and the Decorator and Builder sections of this document; reviewing teammates' pull requests; combining the team's documentation into this document |
| Nour | ChatGPT (OpenAI) | Configuring the development environment; understanding the Command pattern; generating and explaining Java code; generating unit tests; preparing UML and sequence diagrams; drafting documentation |
| Nur | OpenAI Codex | Connecting the consoles in `Main`; updating the class diagram; adding the end-to-end test; drafting the State explanation and sequence diagram from the implementation |

All code was compiled and all tests were run locally with Maven and JDK 17.
