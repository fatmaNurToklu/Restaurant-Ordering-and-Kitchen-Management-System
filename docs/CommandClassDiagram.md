# Command Pattern - UML Class Diagram

```mermaid
classDiagram
    class Command {
        <<interface>>
        +execute() CommandResult
    }

    class CommandInvoker {
        +run(Command command) CommandResult
    }

    class SubmitOrderCommand {
        -KitchenQueue kitchenQueue
        -Order order
        +execute() CommandResult
    }

    class StartNextOrderCommand {
        -KitchenQueue kitchenQueue
        +execute() CommandResult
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
        +status() CommandStatus
        +startedOrder() Optional~Order~
    }

    class CommandStatus {
        <<enumeration>>
        SUCCESS
        EMPTY_QUEUE
        INVALID_STATE
    }

    class Order {
        +startPreparing() TransitionResult
        +markReady() TransitionResult
        +deliver() TransitionResult
    }

    class KitchenConsole {
        -Scanner scanner
        -KitchenQueue kitchenQueue
        -CommandInvoker invoker
        -List~Order~ activeOrders
        +run() void
    }

    KitchenConsole --> KitchenQueue
    KitchenConsole --> CommandInvoker
    KitchenConsole --> "0..*" Order
    KitchenConsole ..> StartNextOrderCommand

    Command <|.. SubmitOrderCommand
    Command <|.. StartNextOrderCommand
    CommandInvoker ..> Command
    Command ..> CommandResult
    SubmitOrderCommand --> KitchenQueue
    SubmitOrderCommand --> Order
    StartNextOrderCommand --> KitchenQueue
    KitchenQueue --> "0..*" Order
    KitchenQueue ..> CommandResult
    CommandResult --> CommandStatus
    CommandResult --> "0..1" Order
```
