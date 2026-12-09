package restaurant.kitchen;

public class CommandInvoker {

    public CommandResult run(Command command) {
        return command.execute();
    }
}
