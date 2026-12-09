package restaurant.kitchen;

/** A kitchen operation packaged as an object. Command in the Command pattern. */
public interface Command {

    /** Performs the operation and reports its outcome. */
    CommandResult execute();
}
