package edu.campus.booking.model.state;

import edu.campus.booking.model.Booking;

/** Concrete state: the booking is confirmed and holds its slot. */
public final class ConfirmedState extends AbstractBookingState {
    public static final ConfirmedState INSTANCE = new ConfirmedState();

    private ConfirmedState() { }

    @Override
    public void checkIn(Booking booking) { booking.setState(CheckedInState.INSTANCE); }

    @Override
    public void complete(Booking booking) { booking.setState(CompletedState.INSTANCE); }

    @Override
    public void cancel(Booking booking) { booking.setState(CancelledState.INSTANCE); }

    @Override
    public boolean holdsSlot() { return true; }

    @Override
    public String name() { return "CONFIRMED"; }
}
