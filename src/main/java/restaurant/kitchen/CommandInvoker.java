package restaurant.kitchen;

/**
 * Runs commands for the consoles without knowing what each command does.
 * Invoker in the Command pattern.
 */
public class CommandInvoker {

    public CommandResult run(Command command) {
        return command.execute();
    }
}
