package edu.campus.booking.command;

/**
 * Command pattern: <b>Command</b> interface. Each user operation on bookings is an object
 * that can be executed by the {@link CommandManager} (Invoker), recorded in the history and,
 * where it makes sense, undone.
 */
public interface BookingCommand {
    void execute();

    void undo();

    /** Whether {@link #undo()} is supported for this command. */
    default boolean isUndoable() { return true; }

    /** Text shown in the operation history. */
    String describe();
}
