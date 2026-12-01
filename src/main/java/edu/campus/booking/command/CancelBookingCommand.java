package edu.campus.booking.command;

import edu.campus.booking.service.BookingService;

/** Concrete command: cancel a booking. Undo reinstates it if the slot is still free. */
public final class CancelBookingCommand implements BookingCommand {
    private final BookingService receiver;
    private final String bookingId;

    public CancelBookingCommand(BookingService receiver, String bookingId) {
        this.receiver = receiver;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() { receiver.cancel(bookingId); }

    @Override
    public void undo() { receiver.reinstate(bookingId); }

    @Override
    public String describe() { return "Cancel " + bookingId; }
}
