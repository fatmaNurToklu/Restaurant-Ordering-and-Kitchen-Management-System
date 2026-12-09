# Design Document — State

An order starts in `Placed` and advances through `Preparing`, `Ready`, and `Delivered`. The kitchen must reject actions that skip or repeat a step. An early delivery attempt leaves the order in `Preparing` so it can still be marked ready and delivered later.

## Design and pattern mapping

| Pattern | Problem | Participant roles and classes |
|---|---|---|
| State | Enforce the order lifecycle and preserve the current status when an action is rejected. | Context: `Order`. State: `OrderState`. Concrete states: `PlacedState`, `PreparingState`, `ReadyState`, and `DeliveredState`. |

`Order` delegates `startPreparing()`, `markReady()`, and `deliver()` to its current `OrderState`. The interface defaults to returning `INVALID_STATE`. Each concrete state overrides its permitted action and calls `Order.transitionTo(...)` to install the next state and return `SUCCESS`. `DeliveredState` uses the default rejection for all three actions. The console reads `OrderStatus` and translates each `TransitionResult` into a message.

`KitchenQueue` calls `startPreparing()` on the order at the front and removes it only after `SUCCESS`. `KitchenConsole` calls `markReady()` and `deliver()` on the active order selected by the user. A successful delivery removes that order from the console's active list.

## Rationale and trade-offs

We considered storing only an `OrderStatus` enum and using a `switch` to choose the outcome of each action. A table of allowed transitions could also capture the current lifecycle in fewer classes. State keeps each action's behavior with the state that permits it, so the three operations on `Order` can use the same delegation structure. The cost is four concrete classes and an interface for a short lifecycle. Reading the full lifecycle requires following the transitions across those classes.

## Sequence diagram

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

## Verification

`OrderTest` checks the full lifecycle and that invalid actions preserve the current status. `KitchenCommandTest` checks that a rejected transition preserves the queue. `MainTest` exercises both consoles through the application entry point and checks that an active order survives a return to the main menu.

## AI usage

OpenAI Codex assisted with connecting the consoles in `Main`, updating the class diagram, adding the end-to-end test, and drafting this State explanation and sequence diagram from the implementation.
