package edu.campus.booking.model.state;

import edu.campus.booking.model.Booking;
import edu.campus.booking.model.BookingException;

/** Default behaviour: every transition is invalid. Concrete states override only what they allow. */
abstract class AbstractBookingState implements BookingState {

    protected BookingException invalid(Booking booking, String action) {
        return new BookingException("Cannot " + action + " booking " + booking.getId()
                + " because it is " + name() + ".");
    }

    @Override
    public void checkIn(Booking booking) { throw invalid(booking, "check in"); }

    @Override
    public void complete(Booking booking) { throw invalid(booking, "complete"); }

    @Override
    public void cancel(Booking booking) { throw invalid(booking, "cancel"); }

    @Override
    public void reinstate(Booking booking) { throw invalid(booking, "reinstate"); }

    @Override
    public String toString() { return name(); }
}
