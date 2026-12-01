package edu.campus.parking.command;

/**
 * Command pattern: <b>Command</b> interface. Each operation on reservations is an object that
 * the {@link CommandManager} (Invoker) executes, records and, where it makes sense, undoes.
 */
public interface ParkingCommand {
    void execute();

    void undo();

    default boolean isUndoable() { return true; }

    /** Text shown in the operation history. */
    String describe();
}
