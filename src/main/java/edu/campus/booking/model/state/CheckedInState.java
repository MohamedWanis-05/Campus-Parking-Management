package edu.campus.booking.model.state;

import edu.campus.booking.model.Booking;
import edu.campus.booking.model.BookingException;

/** Concrete state: the user has arrived and the facility is in use. It can only be completed. */
public final class CheckedInState extends AbstractBookingState {
    public static final CheckedInState INSTANCE = new CheckedInState();

    private CheckedInState() { }

    @Override
    public void complete(Booking booking) { booking.setState(CompletedState.INSTANCE); }

    @Override
    public void cancel(Booking booking) {
        throw new BookingException("Booking " + booking.getId()
                + " is already in use (CHECKED_IN); complete it instead of cancelling.");
    }

    @Override
    public boolean holdsSlot() { return true; }

    @Override
    public String name() { return "CHECKED_IN"; }
}
