# Command Design Pattern

## 1. Problem

The restaurant system needs to support different kitchen
operations, including submitting orders and starting order
preparation.

If the console performs these operations directly, it
becomes tightly coupled to the kitchen management logic.

## 2. Solution

The Command Pattern encapsulates each operation inside
a separate command object.

The console creates a command and passes it to the
CommandInvoker. The invoker executes the command without
knowing its internal implementation.

Each concrete command delegates its operation to
KitchenQueue.

## 3. Pattern Roles

| Role | Class |
|---|---|
| Command | Command |
| Invoker | CommandInvoker |
| Concrete Command | SubmitOrderCommand |
| Concrete Command | StartNextOrderCommand |
| Receiver | KitchenQueue |
| Client | CustomerConsole / KitchenConsole |

## 4. Selection Rationale

The Command Pattern was selected because it separates
the console from kitchen operations.

It provides a consistent execution interface and allows
new commands to be introduced without modifying the
CommandInvoker.

It also makes individual operations easier to test.

## 5. Alternative Approaches

An alternative approach is to call KitchenQueue methods
directly from the console.

This would require fewer classes but would couple the
console more closely to kitchen operations.

Another alternative is to use the Strategy Pattern.
However, Strategy focuses on interchangeable algorithms,
while Command represents executable requests.

## 6. Advantages

- Separation of responsibilities.
- Reduced coupling.
- Improved extensibility.
- Consistent command execution.
- Easier unit testing.

## 7. Trade-offs

- Additional classes and interfaces.
- Increased structural complexity.
- Additional indirection for simple operations.

## 8. Kitchen Queue

KitchenQueue uses ArrayDeque to implement FIFO
(First In, First Out).

The first order is retrieved using peek().
The order is removed using poll() only after its
transition to Preparing succeeds.

Rejected transitions leave the queue unchanged.

## 9. Integration with State Pattern

KitchenQueue delegates the state transition to
Order.startPreparing().

The Order object determines whether the transition
is valid.

KitchenQueue does not directly modify the order state.

## 10. Testing

Six automated JUnit 5 tests were executed against the integrated team implementation:

- Successful order submission.
- Successful preparation.
- FIFO ordering.
- Empty queue handling.
- Invalid transition and queue preservation.
- Starting a second order before the first is delivered.

Results:
Tests: 6
Failures: 0
Errors: 0
Skipped: 0

These tests use the team's actual domain implementations.
All 25 team unit tests passed. Full console end-to-end testing remains necessary.

## 11. AI Usage

ChatGPT was used for:

- Development environment configuration.
- Understanding the Command Pattern.
- Generating and explaining Java implementation code.
- Generating unit tests.
- Preparing UML and sequence diagrams.
- Drafting project documentation.

The code was compiled and the automated tests were
executed locally using Maven and JDK 17.
