package restaurant.kitchen;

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
