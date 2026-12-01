package edu.campus.booking.command;

import edu.campus.booking.service.BookingService;

/** Concrete command: complete a booking and release its slot. Not undoable (final state). */
public final class CompleteBookingCommand implements BookingCommand {
    private final BookingService receiver;
    private final String bookingId;

    public CompleteBookingCommand(BookingService receiver, String bookingId) {
        this.receiver = receiver;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() { receiver.complete(bookingId); }

    @Override
    public void undo() { throw new UnsupportedOperationException("Completion cannot be undone"); }

    @Override
    public boolean isUndoable() { return false; }

    @Override
    public String describe() { return "Complete " + bookingId; }
}
