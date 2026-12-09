# UML Class Diagram

**CSE351 · Restaurant Ordering and Kitchen Management System**

The diagram shows the overall structure of the system, grouped by package. The table lists the classes that play each pattern role.

| Pattern | Participants |
|---|---|
| Decorator | `MenuItem` (Component), `BaseMenuItem` (ConcreteComponent), `AddOnDecorator` (Decorator), `CheeseDecorator` and `SauceDecorator` (ConcreteDecorator) |
| Builder | `OrderBuilder` (Builder), `Order` (Product), `CustomerConsole` (Director) |
| State | `Order` (Context), `OrderState` (State), `PlacedState`, `PreparingState`, `ReadyState`, `DeliveredState` (ConcreteState) |
| Command | `Command` (Command), `SubmitOrderCommand` and `StartNextOrderCommand` (ConcreteCommand), `CommandInvoker` (Invoker), `KitchenQueue` (Receiver), `CustomerConsole` and `KitchenConsole` (Client) |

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
    Main ..> CustomerConsole : creates (planned)
    Main ..> KitchenConsole : creates (planned)
```

## Notes

- Private helper methods are omitted. Fields, constructors, and public, protected, and package-private members are shown.
- The three transition methods of `OrderState` are `default` methods that return `INVALID_STATE`. Each concrete state overrides only the transition it allows.
- `getName()` and `getPrice()` in `AddOnDecorator` are `final`, so every add-on combines names and prices the same way.
- The `Main` relationships are marked *planned*: `Main` still only prints the title. Update them when `Main` is connected to both consoles (B06).

- `OrderState` and the four concrete state classes are package-private. Code outside the `order` package sees only `OrderStatus` and `TransitionResult`.
- `Order.transitionTo()` is package-private (`~`), so only state objects can change an order's state.
- `Main` creates one `Scanner`, one `KitchenQueue`, and one `CommandInvoker` and passes them to both consoles, as agreed in B01. It reuses the same `KitchenConsole` instance so active orders remain available after returning to the main menu.
