package edu.campus.booking.command;

import edu.campus.booking.model.Booking;
import edu.campus.booking.model.BookingRequest;
import edu.campus.booking.service.BookingService;

/** Concrete command: create a booking. Undo cancels the booking that was created. */
public final class CreateBookingCommand implements BookingCommand {
    private final BookingService receiver;
    private final BookingRequest request;
    private Booking created;

    public CreateBookingCommand(BookingService receiver, BookingRequest request) {
        this.receiver = receiver;
        this.request = request;
    }

    @Override
    public void execute() {
        created = receiver.createBooking(request);
    }

    @Override
    public void undo() {
        receiver.cancel(created.getId());
    }

    public Booking getCreated() { return created; }

    @Override
    public String describe() {
        return created == null ? "Create booking (not executed)"
                : "Create " + created.getId() + " (" + created.getFacility().getName() + " " + created.getSlot() + ")";
    }
}
