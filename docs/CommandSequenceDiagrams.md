# Command Pattern - Sequence Diagrams

## 1. Submit Order Command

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

## 2. Start Next Order Command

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
