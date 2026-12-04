# B01 — Shared Interfaces and Integration Rules

**CSE351 · Restaurant Ordering and Kitchen Management System**

Domain classes enforce business rules. The console turns operation results into user-facing messages.

## 1. Menu, Builder, and Order — Yaren and Nur

| Topic | Agreement |
|---|---|
| Menu item interface | `MenuItem` exposes `String getName()` and `BigDecimal getPrice()`. Prices are in Turkish lira. Initialize fixed prices with expressions such as `new BigDecimal("125.00")`. Each decorator uses `.add()` to add its price to the wrapped item's price. |
| Builder methods | `OrderBuilder addItem(MenuItem item)` adds the item and returns the same builder. `Order build()` creates the order through `public Order(List<MenuItem> items)`. Every new order starts in `Placed`. |
| Empty orders | `build()` throws `IllegalStateException` if no items have been selected. The customer console catches it at the `build()` call, displays “Add at least one item before submitting the order,” and returns to item selection without running the submission command. The `Order` constructor throws `IllegalArgumentException` if called directly with an empty list. |
| Builder lifetime | Create one builder per order. Use that builder for all items in the order. `Order` stores a snapshot using `List.copyOf(items)`. Menu items and decorators are immutable, so later selections leave completed orders unchanged. |

## 2. State, Kitchen Queue, and Command — Nur and Nour

| Topic | Agreement |
|---|---|
| State transitions | `Order.startPreparing()`, `Order.markReady()`, and `Order.deliver()` return `TransitionResult.SUCCESS` or `TransitionResult.INVALID_STATE`. The current State object decides whether the transition is allowed. A rejected transition leaves the state unchanged. |
| FIFO queue | `KitchenQueue` uses `peek()` to read the first order and then calls `startPreparing()`. It removes the order only on `SUCCESS`. If the transition is rejected, the order stays at the front. An empty queue yields `EMPTY_QUEUE`. |
| Command interface | `CommandResult execute()` and `CommandResult CommandInvoker.run(Command command)` return a result with status `SUCCESS`, `EMPTY_QUEUE`, or `INVALID_STATE`. Only a successful `StartNextOrderCommand` result carries the started `Order`. The order field is also empty for a successful `SubmitOrderCommand`. CommandResult exposes CommandStatus status() and Optional<Order> startedOrder(). startedOrder() returns Optional.empty() whenever the result carries no order.|
| Order submission | The customer console calls `invoker.run(new SubmitOrderCommand(kitchenQueue, order))`. The command adds the order to the shared queue, and the console displays the result. |
| Active orders | The kitchen console adds each successfully started order to `activeOrders`. The user selects an active order to mark it ready or deliver it. The console removes the order from the list after successful delivery. |
| Starting the second order | The second order can start before the first is delivered. FIFO governs the order in which preparation starts. In the demo, deliver the first order before calling `StartNextOrderCommand` again so the audience can follow its full lifecycle. |

`TransitionResult` describes the outcome of an order state transition. `CommandResult` describes the outcome of a kitchen command and carries the started order when applicable.

## 3. Project Setup and Console Integration — All Three Members

- **Tools and layout.** Use JDK 17, Maven with Maven Wrapper, and JUnit 5. Put application code in `src/main/java` and tests in `src/test/java`. Use `restaurant` as the base package, with `menu`, `order`, `kitchen`, and `console` subpackages.
- **Shared instances.** `Main` creates one `Scanner`, one `KitchenQueue`, and one `CommandInvoker`. The main menu calls `CustomerConsole.run()` or `KitchenConsole.run()`. Selecting **Back** returns control to `Main`. Reuse the same kitchen console instance so active orders remain available after returning to the main menu.
- **README commands.** Build with `./mvnw package`. Test with `./mvnw test`. Run after building with `java -cp target/classes restaurant.Main`.
- **B01 pull request.** Confirm the shared method signatures, result types, and second-order rule. Verify the project on all three computers before merging the initial PR into `main`.

## 4. B09 — Demo and Acceptance Tests

### End-to-end demo

1. Submit an order with cheese and sauce, followed by a plain order.
2. Run `StartNextOrderCommand` once. Verify that the first order moves to `Preparing` and the second remains queued in `Placed`.
3. Attempt to deliver the first order while it is `Preparing`. Verify that the result is `INVALID_STATE` and the order stays in `Preparing`.
4. Mark the first order as `Ready`, then deliver it. Run `StartNextOrderCommand` again to start the second order.

### Separate automated tests

| Case | Expected result |
|---|---|
| Call `StartNextOrderCommand` again while the first order is still `Preparing`. | The second order also moves to `Preparing`. |
| The order at the front rejects `startPreparing()`. | The command returns `INVALID_STATE`, and the same order stays at the front of the queue. |
| Call `StartNextOrderCommand` with an empty queue. | The command returns `EMPTY_QUEUE`. |