package edu.campus.booking.model.state;

import edu.campus.booking.model.Booking;

/** Concrete state: the booking was cancelled and its slot released. Only an undo can reinstate it. */
public final class CancelledState extends AbstractBookingState {
    public static final CancelledState INSTANCE = new CancelledState();

    private CancelledState() { }

    @Override
    public void reinstate(Booking booking) { booking.setState(ConfirmedState.INSTANCE); }

    @Override
    public boolean holdsSlot() { return false; }

    @Override
    public String name() { return "CANCELLED"; }
}
