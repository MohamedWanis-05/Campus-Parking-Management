package edu.campus.parking.command;

import edu.campus.parking.model.ParkingException;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * Command pattern: <b>Invoker</b>. Executes commands, keeps the operation history and an undo
 * stack. It knows nothing about parking, only about {@link ParkingCommand}s.
 */
public final class CommandManager {
    private final Deque<ParkingCommand> undoStack = new ArrayDeque<>();
    private final List<String> history = new ArrayList<>();

    /** Runs the command; a command that throws is not recorded. */
    public void execute(ParkingCommand command) {
        command.execute();
        history.add(command.describe());
        if (command.isUndoable()) {
            undoStack.push(command);
        } else {
            // A non-undoable step changes the world; earlier commands can no longer be reversed safely.
            undoStack.clear();
        }
    }

    public String undo() {
        if (undoStack.isEmpty()) {
            throw new ParkingException("Nothing to undo.");
        }
        ParkingCommand command = undoStack.peek();
        command.undo();          // may throw; then the command stays on the stack
        undoStack.pop();
        String text = "Undo: " + command.describe();
        history.add(text);
        return text;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public List<String> getHistory() {
        return Collections.unmodifiableList(history);
    }
}
