package restaurant.kitchen;

/**
 * Starts the next order in the kitchen queue. ConcreteCommand in the Command
 * pattern; the kitchen console runs it.
 */
public class StartNextOrderCommand implements Command {

    private final KitchenQueue kitchenQueue;

    public StartNextOrderCommand(KitchenQueue kitchenQueue) {
        this.kitchenQueue = kitchenQueue;
    }

    @Override
    public CommandResult execute() {
        return kitchenQueue.startNextOrder();
    }
}
