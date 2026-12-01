package edu.campus.booking.command;

import edu.campus.booking.service.BookingService;

/** Concrete command: check in to a booking. Not undoable (the user physically arrived). */
public final class CheckInBookingCommand implements BookingCommand {
    private final BookingService receiver;
    private final String bookingId;

    public CheckInBookingCommand(BookingService receiver, String bookingId) {
        this.receiver = receiver;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() { receiver.checkIn(bookingId); }

    @Override
    public void undo() { throw new UnsupportedOperationException("Check-in cannot be undone"); }

    @Override
    public boolean isUndoable() { return false; }

    @Override
    public String describe() { return "Check in " + bookingId; }
}
