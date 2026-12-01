package edu.campus.booking.model.state;

import edu.campus.booking.model.Booking;

/**
 * State pattern: <b>State</b> interface.
 * <pre>
 *            checkIn             complete
 *  CONFIRMED --------> CHECKED_IN --------> COMPLETED
 *      |  ^ \______________________________/^
 *      |  |              complete
 *  cancel | reinstate (undo of a cancel)
 *      v  |
 *  CANCELLED
 * </pre>
 * Every transition that is not drawn above is rejected with a clear message.
 */
public interface BookingState {
    void checkIn(Booking booking);
    void complete(Booking booking);
    void cancel(Booking booking);
    void reinstate(Booking booking);

    /** Whether a booking in this state still occupies the facility slot. */
    boolean holdsSlot();

    String name();
}
